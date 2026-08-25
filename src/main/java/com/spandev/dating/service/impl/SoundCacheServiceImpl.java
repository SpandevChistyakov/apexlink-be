package com.spandev.dating.service.impl;

import com.spandev.dating.dto.GlobalSoundSettingsDto;
import com.spandev.dating.entity.SoundNotificationSettings;
import com.spandev.dating.entity.User;
import com.spandev.dating.mapper.SoundMapper;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.SoundNotificationSettingsRepository;
import com.spandev.dating.service.iface.SoundCacheService;
import com.spandev.dating.service.iface.SoundService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class SoundCacheServiceImpl implements SoundCacheService {

    private final SoundNotificationSettingsRepository soundRepository;

    private final SoundMapper mapper;

    @Override
    @Cacheable(value = "globalSoundSettings", key = "#currentUser.uuidId")
    public GlobalSoundSettingsDto getGlobalSoundSettings(User currentUser) {

        log.info("GlobalSoundSettings. Cache miss. User UUID: {}", currentUser.getUuidId());
        SoundNotificationSettings settings = soundRepository.findByUserUuid(currentUser.getUuidId()).orElse(null);
        return mapper.toDto(settings);
    }
}
