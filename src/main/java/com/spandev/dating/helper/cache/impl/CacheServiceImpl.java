package com.spandev.dating.helper.cache.impl;

import com.github.benmanes.caffeine.cache.stats.CacheStats;
import com.spandev.dating.helper.cache.iface.CacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class CacheServiceImpl implements CacheService {

    private final CacheManager cacheManager;

    @Override
    public Map<String, Object> getCacheStats(String cacheName) {

        Cache cache = cacheManager.getCache(cacheName);
        Map<String, Object> stats = new HashMap<>();

        if (cache instanceof CaffeineCache caffeineCache) {
            // Получаем нативный Caffeine кэш
            com.github.benmanes.caffeine.cache.Cache<Object, Object> nativeCache =
                    caffeineCache.getNativeCache();

            // Базовая статистика
            stats.put("name", cacheName);
            stats.put("size", nativeCache.estimatedSize());

            // Расширенная статистика (если включена recordStats())
            if (nativeCache.stats() != null) {
                CacheStats cacheStats = nativeCache.stats();
                stats.put("hitCount", cacheStats.hitCount());
                stats.put("missCount", cacheStats.missCount());
                stats.put("loadSuccessCount", cacheStats.loadSuccessCount());
                stats.put("loadFailureCount", cacheStats.loadFailureCount());
                stats.put("totalLoadTime", cacheStats.totalLoadTime());
                stats.put("evictionCount", cacheStats.evictionCount());
                stats.put("hitRate", cacheStats.hitRate());
                stats.put("missRate", cacheStats.missRate());
            }

            // Ключи (осторожно - может быть дорогой операцией для больших кэшей)
            stats.put("keys", nativeCache.asMap().keySet());

        } else {
            stats.put("error", "Caffeine cache not found or wrong cache type");
        }

        return stats;
    }

    @Override
    public void clearCache(String cacheName) {

        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.clear();
        }
    }

    @Override
    public void evictFromCache(String cacheName, Object key) {

        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null) {
            cache.evict(key);
        }
    }

    @Override
    public Long getCacheSize(String cacheName) {

        Cache cache = cacheManager.getCache(cacheName);
        if (cache instanceof CaffeineCache caffeineCache) {
            return caffeineCache.getNativeCache().estimatedSize();
        }
        return 0L;
    }
}