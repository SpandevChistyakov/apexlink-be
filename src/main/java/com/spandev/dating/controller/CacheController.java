package com.spandev.dating.controller;

import com.spandev.dating.helper.cache.iface.CacheService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class CacheController {

    private final CacheService cacheService;

    @GetMapping("/cache/stats/{cacheName}")
    public Map<String, Object> getCacheStats(@PathVariable String cacheName) {

        return cacheService.getCacheStats(cacheName);
    }

    @PostMapping("/cache/clear/{cacheName}")
    public String clearCache(@PathVariable String cacheName) {

        cacheService.clearCache(cacheName);
        return "Cache " + cacheName + " cleared";
    }

    @GetMapping("/cache/all-stats")
    public Map<String, Object> getAllCacheStats() {

        Map<String, Object> allStats = new HashMap<>();
        allStats.put("cities", cacheService.getCacheStats("cities"));
        // Добавить другие кэши по мере необходимости
        return allStats;
    }
}
