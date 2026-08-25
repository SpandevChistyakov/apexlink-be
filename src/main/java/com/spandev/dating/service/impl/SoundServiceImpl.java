package com.spandev.dating.service.impl;

import com.spandev.dating.dto.GlobalSoundSettingsDto;
import com.spandev.dating.entity.SoundNotificationSettings;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.SoundMapper;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.SoundNotificationSettingsRepository;
import com.spandev.dating.service.iface.SoundCacheService;
import com.spandev.dating.service.iface.SoundService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.RedisHealthCheck;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class SoundServiceImpl implements SoundService {

    private final SoundNotificationSettingsRepository soundRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    private final SoundCacheService soundCacheService;

    private final SoundMapper mapper;

    private final UserCacheService userCacheService;

    private final RedisHealthCheck redisHealthCheck;

    @Override
    @Transactional
    public GlobalSoundSettingsDto getGlobalSoundSettings(User currentUser) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            // если флаг восстановления активен, то идём в базу, редис восстанавливается после падения
            return fetchFromDB(currentUser);
        } else {

            // проверяем доступность редис
            if (redisHealthCheck.isRedisAvailable()) {

                // если доступен, идём в @Cacheable метод
                return soundCacheService.getGlobalSoundSettings(currentUser);
            } else {

                // если нет, то пишем в базу, что после восстановления редис нужно инвалидировать этот кэш
                // (после восстановления из AOF он может оказаться устаревшим) и получаем данные из базы
                userCacheService.saveCacheableRecovery("globalSoundSettings", String.valueOf(currentUser.getUuidId()));
                return fetchFromDB(currentUser);
            }
        }
    }

    private GlobalSoundSettingsDto fetchFromDB(User currentUser) {

        SoundNotificationSettings settings = soundRepository.findByUserUuid(currentUser.getUuidId()).orElse(null);
        return mapper.toDto(settings);
    }
}
