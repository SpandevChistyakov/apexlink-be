package com.spandev.dating.service.util;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.connection.RedisConnectionCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

@Component
@RequiredArgsConstructor
public class RedisHealthCheck {

    private final RedisTemplate<String, String> redisTemplate;

    private final AtomicBoolean redisAvailable = new AtomicBoolean(true);

    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);

    @PostConstruct
    public void startHealthCheck() {

        scheduler.scheduleAtFixedRate(this::checkRedis, 0, 30, TimeUnit.SECONDS);
    }

    private void checkRedis() {

        try {
            String pong = redisTemplate.execute(RedisConnectionCommands::ping);
            boolean available = "PONG".equals(pong);
            redisAvailable.set(available);
        } catch (Exception e) {
            redisAvailable.set(false);
        }
    }

    public boolean isRedisAvailable() {

        return redisAvailable.get();
    }
}
