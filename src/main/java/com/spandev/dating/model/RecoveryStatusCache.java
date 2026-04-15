package com.spandev.dating.model;

import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecoveryStatusCache {

    private volatile Boolean cachedStatus = null;

    private volatile long lastCheckTime = 0;

    private static final long CACHE_TTL_MS = 1_000;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    public boolean getRecoveryStatus() {

        long now = System.currentTimeMillis();

        // Если кэш свежий — возвращаем его
        if (cachedStatus != null && (now - lastCheckTime) < CACHE_TTL_MS) {
            return cachedStatus;
        }

        // Иначе идём в БД
        try {
            cachedStatus = recoveryRepository.getRecoveryStatus();
            lastCheckTime = now;
            return cachedStatus;
        } catch (Exception e) {
            // Если БД упала — возвращаем последнее известное значение или true (безопасный fallback)
            return cachedStatus != null ? cachedStatus : true;
        }
    }
}
