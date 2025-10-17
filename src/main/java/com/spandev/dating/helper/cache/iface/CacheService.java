package com.spandev.dating.helper.cache.iface;

import java.util.Map;

public interface CacheService {

    Map<String, Object> getCacheStats(String key);

    void clearCache(String cacheName);

    void evictFromCache(String cacheName, Object key);

    Long getCacheSize(String cacheName);
}
