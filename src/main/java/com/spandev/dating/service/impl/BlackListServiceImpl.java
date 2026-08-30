package com.spandev.dating.service.impl;

import com.spandev.dating.dto.BlackLIstDto;
import com.spandev.dating.entity.BlackList;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.BlockUserEvent;
import com.spandev.dating.events.UnblockUserEvent;
import com.spandev.dating.exception.user.SelfPunishException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.BlackListRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.BlackListService;
import com.spandev.dating.service.iface.UserCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.RedisKey.USER_BLACK_LIST;

@Slf4j
@Service
@RequiredArgsConstructor
public class BlackListServiceImpl implements BlackListService {

    private final BlackListRepository blackListRepository;

    private final UserRepository userRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private final UserCacheService cacheService;

    private final RecoveryStatusCache recoveryStatusCache;

    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.cache.black-list-ttl}")
    private long blackListTtl;

    @Override
    @Transactional
    public void addToBlackList(User currentUser, UUID punished) {

        checkIfActionPermitted(currentUser, punished);

        User punishedUser = userRepository.findByUuidId(punished).orElseThrow(UserNotFoundException::new);
        String cacheInitKey = USER_BLACK_LIST + currentUser.getUuidId();
        cacheService.deleteByKeyFromRedisTemplate(cacheInitKey);

        blackListRepository.save(
                new BlackList()
                        .setInitUser(currentUser)
                        .setTargetUser(punishedUser)
                        .setCreatedAt(Instant.now())
        );

        eventPublisher.publishEvent(
                new BlockUserEvent()
                        .setChatId(currentUser.getUuidId())
                        .setRecipientUuid(punished)
        );
    }

    @Override
    @Transactional
    public boolean removeFromBlackList(User currentUser, UUID forgiven) {

        User forgivenUser = userRepository.findByUuidId(forgiven).orElseThrow(UserNotFoundException::new);
        String cacheInitKey = USER_BLACK_LIST + currentUser.getUuidId();
        cacheService.deleteByKeyFromRedisTemplate(cacheInitKey);
        blackListRepository.deleteByInitUserAndTargetUser(currentUser, forgivenUser);

        BlackLIstDto blDto = isInBlackList(currentUser, forgiven);

        eventPublisher.publishEvent(
                new UnblockUserEvent()
                        .setChatId(currentUser.getUuidId())
                        .setRecipientUuid(forgiven)
                        .setUserDeleted(currentUser.getDeletionReason() != null)
        );

        // при удалении из ЧС проверяем не был ли пользователь заблокирован админом / удалился или заблокировал текущего
        return forgivenUser.getDeletionReason() != null || blDto.isHeBlockedMe();
    }

    @Override
    @Transactional(readOnly = true)
    public BlackLIstDto isInBlackList(User currentUser, UUID userUuid) {

        if (currentUser.getUuidId().equals(userUuid)) {

            return new BlackLIstDto()
                    .setIBlockedHim(false)
                    .setHeBlockedMe(false);
        }

        User target = userRepository.findByUuidId(userUuid).orElseThrow(UserNotFoundException::new);

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            return findOutFromDB(currentUser, target);
        } else {

            try {

                String currentUserKey = USER_BLACK_LIST + currentUser.getUuidId();
                String targetUserKey = USER_BLACK_LIST + userUuid;

                String currentUserBL = redisTemplate.opsForValue().get(currentUserKey);
                String targetUserBL = redisTemplate.opsForValue().get(targetUserKey);

                BlackLIstDto blackLIstDto = new BlackLIstDto();
                buildBlackListDto(blackLIstDto, currentUserBL, currentUserKey, currentUser, target, "current");
                buildBlackListDto(blackLIstDto, targetUserBL, targetUserKey, target, currentUser, "target");

                return blackLIstDto;

            } catch (Exception e) {

                return findOutFromDB(currentUser, target);
            }
        }
    }

    private void buildBlackListDto(BlackLIstDto blackLIstDto, String bl, String cacheKey, User currentUser, User target, String userType) {

        if (bl == null) {

            // Ключа нет в кэше
            handleNullCacheKey(blackLIstDto, cacheKey, currentUser, target, userType);
        } else if (bl.isEmpty()) {

            // Пользователя нет в ЧС
            if ("current".equals(userType)) {
                blackLIstDto.setIBlockedHim(false);
            } else {
                blackLIstDto.setHeBlockedMe(false);
            }
        } else {

            List<UUID> list = Arrays.stream(bl.split(","))
                    .filter(s -> !s.isBlank())
                    .map(UUID::fromString)
                    .toList();

            boolean blocked = list.contains(target.getUuidId());
            if ("current".equals(userType)) {
                blackLIstDto.setIBlockedHim(blocked);
            } else {
                blackLIstDto.setHeBlockedMe(blocked);
            }
        }
    }

    private BlackLIstDto findOutFromDB(User currentUser, User target) {

        Optional<BlackList> iBlockedHim = blackListRepository.findByInitUserAndTargetUser(currentUser, target);
        // Меняем пользователей местами
        Optional<BlackList> heBlockedMe = blackListRepository.findByInitUserAndTargetUser(target, currentUser);

        return new BlackLIstDto()
                .setIBlockedHim(iBlockedHim.isPresent())
                .setHeBlockedMe(heBlockedMe.isPresent());
    }

    private List<UUID> buildUserBLFromDB(User currentUser) {

        return blackListRepository.findByInitUser(currentUser);
    }

    private void handleNullCacheKey(BlackLIstDto blackLIstDto, String cacheInitKey, User currentUser, User target, String userType) {

        List<UUID> userBl = buildUserBLFromDB(currentUser);
        if (!userBl.isEmpty()) {

            String serialized = userBl.stream()
                    .map(UUID::toString)
                    .collect(Collectors.joining(","));
            redisTemplate.opsForValue().set(cacheInitKey, serialized, blackListTtl, TimeUnit.SECONDS);

            boolean blocked = userBl.contains(target.getUuidId());
            if ("current".equals(userType)) {
                blackLIstDto.setIBlockedHim(blocked);
            } else {
                blackLIstDto.setHeBlockedMe(blocked);
            }
        } else {
            redisTemplate.opsForValue().set(
                    cacheInitKey,
                    "",
                    blackListTtl,
                    TimeUnit.SECONDS);

            if ("current".equals(userType)) {
                blackLIstDto.setIBlockedHim(false);
            } else {
                blackLIstDto.setHeBlockedMe(false);
            }
        }
    }

    private void checkIfActionPermitted(User currentUser, UUID punished) {

        if (currentUser.getUuidId().equals(punished)) {

            log.warn("Самого себя добавлять в ЧС запрещено. UserUuid: {}", currentUser.getUuidId());
            throw new SelfPunishException();
        }
    }
}
