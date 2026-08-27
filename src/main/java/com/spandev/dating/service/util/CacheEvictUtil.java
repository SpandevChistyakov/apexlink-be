package com.spandev.dating.service.util;

import com.spandev.dating.entity.cacheRecovery.CacheableRecovery;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.CacheableRecoveryRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheEvictUtil {

    private final RecoveryStatusCache recoveryStatusCache;

    private final CacheableRecoveryRepository cacheableRecoveryRepository;

    private final RedisTemplateRecoveryRepository templateRecoveryRepository;

    @Transactional
    public void evictWithFallback(String cacheName, String cacheKey, Runnable evictAction) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            saveCacheableRecovery(cacheName, cacheKey);
            return;
        }

        try {

            evictAction.run();
        } catch (Exception e) {

            handleRedisUnavailable();
            saveCacheableRecovery(cacheName, cacheKey);
        }
    }

    private void saveCacheableRecovery(String cacheName, String cacheKey) {

        CacheableRecovery recovery = new CacheableRecovery()
                .setCacheName(cacheName)
                .setCacheKey(cacheKey);

        cacheableRecoveryRepository.save(recovery);
    }

    private void handleRedisUnavailable() {

        log.warn("Ошибка! Redis недоступен. Устанавливаю флаг восстановления в TRUE, пишу в таблицу CacheableRecovery");
        templateRecoveryRepository.setRecoveryStatus(true);
    }
}
