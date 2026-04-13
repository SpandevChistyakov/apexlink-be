package com.spandev.dating.scheduler.util;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.RedisConnectionCommands;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class SchedulerUtil {

    private final RedisTemplate<String, String> redisTemplate;

    /**
     * Проверяет, доступен ли Redis.
     * Отправляет PING и ждет ответа PONG.
     */
    public boolean isRedisAvailable() {

        try {

            String pong = redisTemplate.execute(RedisConnectionCommands::ping);
            return "PONG".equals(pong);
        } catch (Exception e) {

            log.error("Ошибка при проверке Redis: {}", e.getMessage());
            return false;
        }
    }
}
