package com.spandev.dating.configuration;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.jetbrains.annotations.NotNull;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager() {
            @NotNull
            @Override
            protected com.github.benmanes.caffeine.cache.Cache<Object, Object> createNativeCaffeineCache(String name) {
                Caffeine<Object, Object> builder = Caffeine.newBuilder();

                switch (name) {
                    case "cities":
                        builder.initialCapacity(50)
                                .maximumSize(1000)
                                .expireAfterWrite(30, TimeUnit.DAYS)
                                .recordStats(); // ← ВКЛЮЧИТЬ СТАТИСТИКУ!
                        break;
                    default:
                        builder.initialCapacity(100)
                                .maximumSize(1000)
                                .expireAfterWrite(10, TimeUnit.MINUTES)
                                .recordStats(); // ← ВКЛЮЧИТЬ СТАТИСТИКУ!
                }

                return builder.build();
            }
        };

        // Предварительно создаем кэши
        cacheManager.setCacheNames(List.of("cities"));
        return cacheManager;
    }
}