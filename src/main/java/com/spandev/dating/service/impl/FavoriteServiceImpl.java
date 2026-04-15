package com.spandev.dating.service.impl;

import com.spandev.dating.dto.favorite.FavoriteRequestDto;
import com.spandev.dating.entity.Favorite;
import com.spandev.dating.entity.User;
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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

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

    @Override
    @Transactional
    public Integer processFavorite(FavoriteRequestDto requestDto, User currentUser) {

        checkIfProcessGranted(requestDto, currentUser);
        User targetUser = userRepository.findByUuidId(requestDto.getTargetUserUuid()).orElseThrow(UserNotFoundException::new);

        if (ADD_FAVORITE.equals(requestDto.getEventType())) {

            checkLimit(currentUser);
            checkPresenceInFavorite(requestDto, currentUser);
            favoriteRepository.save(
                    new Favorite()
                            .setUser(currentUser)
                            .setTargetUser(targetUser)
                            .setCreatedAt(Instant.now())
            );

            handleFavoriteSet(requestDto, currentUser, ADD);
        } else if (REVOKE_FAVORITE.equals(requestDto.getEventType())) {

            favoriteRepository.deleteByUserUuidIdAndTargetUserUuidId(currentUser.getUuidId(), requestDto.getTargetUserUuid());
            handleFavoriteSet(requestDto, currentUser, REMOVE);
        }

        return getFavoriteCnt(currentUser);
    }

    private Integer getFavoriteCnt(User currentUser) {

        String cacheKey = USER_FAVORITE_SET + currentUser.getUuidId();

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {
            return favoriteRepository.countByUserUuidId(currentUser.getUuidId());
        }

        try {

            Boolean keyExists = redisTemplate.hasKey(cacheKey);
            if (keyExists) {

                Set<String> cacheSet = redisTemplate.opsForSet().members(cacheKey);
                if (cacheSet == null) {

                    return getFavoriteFromDB(currentUser, cacheKey);
                }
                return cacheSet.size();
            } else {

                return getFavoriteFromDB(currentUser, cacheKey);
            }
        } catch (Exception e) {
            log.error("Redis error for getFavoriteCnt", e);
            recoveryRepository.setRecoveryStatus(true);
            return favoriteRepository.countByUserUuidId(currentUser.getUuidId());
        }
    }

    private int getFavoriteFromDB(User currentUser, String cacheKey) {

        List<UUID> favorites = favoriteRepository.findAllFavorites(currentUser.getUuidId());
        List<String> uuids = favorites.stream().map(UUID::toString).toList();

        if (!uuids.isEmpty()) {
            redisTemplate.opsForSet().add(cacheKey, uuids.toArray(new String[0]));
        }

        return uuids.size();
    }

    private void checkIfProcessGranted(FavoriteRequestDto requestDto, User currentUser) {

        if (!requestDto.getUserUuid().equals(currentUser.getUuidId())) {

            log.error("Разные UUID в FavoriteRequestDto ({}) и currentUser ({})", requestDto.getUserUuid(), currentUser.getUuidId());
            throw new IllegalStateException(String.format("Разные UUID в FavoriteRequestDto (%s) и currentUser (%s)",
                    requestDto.getUserUuid(), currentUser.getUuidId()));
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

        } catch (Exception e) {

            cacheUtil.setRecoveryFlagAndSave(SET, operation, cacheKey, value);
        }
    }
}
