package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ChatMuteDto;
import com.spandev.dating.dto.ChatMuteRequest;
import com.spandev.dating.entity.MuteInterval;
import com.spandev.dating.entity.User;
import com.spandev.dating.exception.common.EntityNotFoundException;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.MuteIntervalRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.MuteService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.CacheEvictUtil;
import com.spandev.dating.service.util.MuteCacheUtil;
import com.spandev.dating.service.util.PermissionUtil;
import com.spandev.dating.service.util.RedisHealthCheck;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;

import static com.spandev.dating.constant.RedisKey.CHAT_MUTE_INTERVAL;

@Slf4j
@Service
@RequiredArgsConstructor
public class MuteServiceImpl implements MuteService {

    private final MuteIntervalRepository muteRepository;

    private final MuteCacheUtil muteCacheUtil;

    private final UserRepository userRepository;

    private final UserCacheService userCacheService;

    private final RecoveryStatusCache recoveryStatusCache;

    private final RedisHealthCheck redisHealthCheck;

    private final MuteCacheUtil cacheUtil;

    private final PermissionUtil permissionUtil;

    private final CacheEvictUtil cacheEvictUtil;

    @Override
    @Transactional
    public void muteChat(ChatMuteRequest muteRequest, User currentUser) {

        permissionUtil.checkPermission(muteRequest.getChatId(), currentUser, "MuteChat");
        Optional<MuteInterval> optInterval = muteRepository.findByUuids(currentUser.getUuidId(), muteRequest.getChatId());
        Instant muteUntil = muteRequest.getInterval() != null ?
                Instant.now().plus(muteRequest.getInterval().getSeconds(), ChronoUnit.SECONDS) :
                null;

        if (optInterval.isEmpty()) {

            User chatMate = userRepository.findByUuidId(muteRequest.getChatId()).orElseThrow(EntityNotFoundException::new);
            muteRepository.save(
                    new MuteInterval()
                            .setUser(currentUser)
                            .setChatMate(chatMate)
                            .setMuteUntil(muteUntil)
            );
        } else {

            MuteInterval interval = optInterval.get();
            interval.setMuteUntil(muteUntil);
        }

        cacheEvictUtil.evictWithFallback(
                CHAT_MUTE_INTERVAL,
                currentUser.getUuidId().toString(),
                () -> muteCacheUtil.evictMuteChatUntilCache(currentUser.getUuidId()));
    }

    @Override
    @Transactional
    public void unmuteChat(ChatMuteRequest muteRequest, User currentUser) {

        permissionUtil.checkPermission(muteRequest.getChatId(), currentUser, "UnmuteChat");
        muteRepository.deleteByUsers(currentUser.getUuidId(), muteRequest.getChatId());
        cacheEvictUtil.evictWithFallback(
                CHAT_MUTE_INTERVAL,
                currentUser.getUuidId().toString(),
                () -> muteCacheUtil.evictMuteChatUntilCache(currentUser.getUuidId()));
    }

    @Override
    public List<ChatMuteDto> getMutedChats(User currentUser) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            // если флаг восстановления активен, то идём в базу, редис восстанавливается после падения
            return cacheUtil.fetchFromDB(currentUser.getUuidId());
        } else {

            // проверяем доступность редис
            if (redisHealthCheck.isRedisAvailable()) {

                // если доступен, идём в @Cacheable метод
                return cacheUtil.getMuteUntil(currentUser.getUuidId());
            } else {

                // если нет, то пишем в базу, что после восстановления редис нужно инвалидировать этот кэш
                // (после восстановления из AOF он может оказаться устаревшим) и получаем данные из базы
                userCacheService.saveCacheableRecovery("chatMuteInterval", String.valueOf(currentUser.getUuidId()));
                return cacheUtil.fetchFromDB(currentUser.getUuidId());
            }
        }
    }
}
