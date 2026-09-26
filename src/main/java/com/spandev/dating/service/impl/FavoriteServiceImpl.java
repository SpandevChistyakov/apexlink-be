package com.spandev.dating.service.impl;

import com.spandev.dating.dto.favorite.FavoriteRequestDto;
import com.spandev.dating.dto.favorite.FavoriteResponseDto;
import com.spandev.dating.entity.Favorite;
import com.spandev.dating.entity.User;
import com.spandev.dating.exception.user.ComoPuedesQuererseTantoException;
import com.spandev.dating.exception.user.FavoriteLimitReachedException;
import com.spandev.dating.exception.user.UserAlreadyFavoriteException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.FavoriteRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.FavoriteService;
import com.spandev.dating.service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.USER_FAVORITE_SET;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteRepository favoriteRepository;

    private final UserRepository userRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final CacheUtil cacheUtil;

    private final RecoveryStatusCache recoveryStatusCache;

    @Value("${app.cache.favorite-list-ttl}")
    private long favoriteTtl;

    @Override
    @Transactional
    public FavoriteResponseDto processFavorite(FavoriteRequestDto requestDto, User currentUser) {

        checkIfProcessGranted(requestDto, currentUser);
        User targetUser = userRepository.findByUuidId(requestDto.getTargetUserUuid())
                .orElseThrow(UserNotFoundException::new);

        FavoriteResponseDto response = new FavoriteResponseDto();
        if (ADD_FAVORITE.equals(requestDto.getEventType())) {

            // ← Блокируем пользователя на время проверки лимита
            User lockedUser = userRepository.findByIdForUpdate(currentUser.getId())
                    .orElseThrow(UserNotFoundException::new);

            checkLimit(lockedUser);
            checkPresenceInFavorite(requestDto, lockedUser);
            favoriteRepository.save(
                    new Favorite()
                            .setUser(lockedUser)
                            .setTargetUser(targetUser)
                            .setCreatedAt(Instant.now())
            );

            handleFavoriteSet(requestDto, currentUser, ADD);
            response.setInFavoriteList(true);
        } else if (REVOKE_FAVORITE.equals(requestDto.getEventType())) {

            favoriteRepository.deleteByUserUuidIdAndTargetUserUuidId(
                    currentUser.getUuidId(), requestDto.getTargetUserUuid());
            handleFavoriteSet(requestDto, currentUser, REMOVE);
            response.setInFavoriteList(false);
        }

        int favoriteCnt = getFavoriteCnt(currentUser);
        response.setFavoriteCnt(favoriteCnt);

        return response;
    }

    @Override
    public Integer getFavoriteCnt(User currentUser) {

        String cacheKey = USER_FAVORITE_SET + currentUser.getUuidId();

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {
            return favoriteRepository.countByUserUuidId(currentUser.getUuidId());
        }

        try {

            Boolean keyExists = redisTemplate.hasKey(cacheKey);
            if (keyExists) {

                Long size = redisTemplate.opsForSet().size(cacheKey);
                return size != null ? size.intValue() : 0;
            } else {

                return cacheIfAbsent(currentUser, cacheKey);
            }
        } catch (Exception e) {

            log.error("Redis error for getFavoriteCnt", e);
            recoveryRepository.setRecoveryStatus(true);
            return favoriteRepository.countByUserUuidId(currentUser.getUuidId());
        }
    }

    private int cacheIfAbsent(User currentUser, String cacheKey) {

        List<String> uuids = getFavoriteFromDB(currentUser);
        if (uuids.isEmpty()) {

            redisTemplate.opsForSet().add(cacheKey);
        } else {

            redisTemplate.opsForSet().add(cacheKey, uuids.toArray(new String[0]));
        }

        redisTemplate.expire(cacheKey, favoriteTtl, TimeUnit.SECONDS);

        return uuids.size();
    }

    private List<String> getFavoriteFromDB(User currentUser) {

        List<UUID> favorites = favoriteRepository.findAllFavorites(currentUser.getUuidId());
        return favorites.stream().map(UUID::toString).toList();
    }

    private void checkIfProcessGranted(FavoriteRequestDto requestDto, User currentUser) {

        if (!Objects.equals(requestDto.getUserUuid(), currentUser.getUuidId())) {

            log.error("Разные UUID в FavoriteRequestDto ({}) и currentUser ({})", requestDto.getUserUuid(), currentUser.getUuidId());
            throw new IllegalStateException(String.format("Разные UUID в FavoriteRequestDto (%s) и currentUser (%s)",
                    requestDto.getUserUuid(), currentUser.getUuidId()));
        }
        if (Objects.equals(currentUser.getUuidId(), requestDto.getTargetUserUuid())) {

            log.error("""
                    
                    Ну нельзяш так любить себя...
                    User UUID: {}
                    """, currentUser.getUuidId());
            throw new ComoPuedesQuererseTantoException("Cannot add yourself in favorite list");
        }
    }

    private void checkPresenceInFavorite(FavoriteRequestDto requestDto, User currentUser) {

        Optional<Favorite> optFavorite =
                favoriteRepository.findByUserUuidAndTargetUserUuid(currentUser.getUuidId(), requestDto.getTargetUserUuid());
        if (optFavorite.isPresent()) {

            throw new UserAlreadyFavoriteException();
        }
    }

    private void checkLimit(User currentUser) {

        int favoriteCnt = favoriteRepository.countByUserUuidId(currentUser.getUuidId());
        boolean premium = currentUser.getPremium().isAfter(Instant.now());
        int limit = premium ? PREMIUM_FAVORITE_CNT : BASE_FAVORITE_CNT;

        if (favoriteCnt >= limit) {

            log.error("Достигнут лимит избранного. {}/{}", favoriteCnt, limit);
            throw new FavoriteLimitReachedException(favoriteCnt + "/" + limit);
        }
    }

    private void handleFavoriteSet(FavoriteRequestDto requestDto, User currentUser, String operation) {

        String cacheKey = USER_FAVORITE_SET + currentUser.getUuidId();
        String value = String.valueOf(requestDto.getTargetUserUuid());

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            cacheUtil.saveCacheRecoveryOperation(SET, operation, cacheKey, value);
            return;
        }

        try {

            if (ADD.equals(operation)) {

                redisTemplate.opsForSet().add(cacheKey, value);
            } else if (REMOVE.equals(operation)) {

                redisTemplate.opsForSet().remove(cacheKey, value);
            }

            redisTemplate.expire(cacheKey, favoriteTtl, TimeUnit.SECONDS);
        } catch (Exception e) {

            cacheUtil.setRecoveryFlagAndSave(SET, operation, cacheKey, value);
        }
    }
}
