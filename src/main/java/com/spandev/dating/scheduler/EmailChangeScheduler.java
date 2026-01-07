package com.spandev.dating.scheduler;

import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import com.spandev.dating.service.iface.ChangeEmailService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailChangeScheduler {

    private final ChangeEmailRequestRepository emailRequestRepository;

    private final ChangeEmailService changeCredentialsService;

    private final RedisTemplate<String, String> redisTemplate;

    private static final String REDIS_KEY_PREFIX = "email_change_expiry:";

    private static final String REDIS_PATTERN = REDIS_KEY_PREFIX + "*";

    @PostConstruct
    @Transactional(readOnly = true)
    public void init() {

        log.info("Инициализация кэша истекающих запросов на смену email...");

        List<ChangeEmailRequest> requests = emailRequestRepository.findAllNotCompleted();

        int loadedCount = 0;
        for (ChangeEmailRequest request : requests) {

            addToCache(request);
            loadedCount++;
        }

        log.info("Загружено {} активных запросов в Redis кэш", loadedCount);
    }

    public void addToCache(ChangeEmailRequest request) {

        long expiryTimestamp = request.getCreatedAt().plus(72, ChronoUnit.HOURS).toEpochMilli() / 1000;

        String redisKey = REDIS_KEY_PREFIX + request.getId();

        redisTemplate.opsForValue().set(redisKey, String.valueOf(expiryTimestamp));

        redisTemplate.expire(redisKey, 73, TimeUnit.HOURS);

        log.debug("Добавлен запрос {} в кэш, истекает: {}",
                request.getId(), LocalDateTime.ofInstant(
                        Instant.ofEpochSecond(expiryTimestamp), ZoneId.of("UTC")));
    }

    @Scheduled(fixedDelay = 60000)  // 60 секунд
    public void checkExpiredRequests() {

        log.info("Проверка истекших запросов на смену email...");

        long now = Instant.now().getEpochSecond();
        Set<String> expiredKeys = findExpiredKeys(now);

        if (expiredKeys.isEmpty()) {
            log.info("Истекших запросов не найдено");
            return;
        }

        log.info("Найдено {} истекших запросов", expiredKeys.size());

        for (String redisKey : expiredKeys) {
            try {
                Long requestId = extractRequestIdFromKey(redisKey);

                if (requestId != null) {
                    // Удаляем из Redis сразу (иденпотентность)
                    redisTemplate.delete(redisKey);

                    // Асинхронно обрабатываем
                    processRequestAsync(requestId);
                }
            } catch (Exception e) {
                log.error("Ошибка обработки ключа {}: {}", redisKey, e.getMessage());
            }
        }
    }

    private Set<String> findExpiredKeys(long currentTimestamp) {

        Set<String> allKeys = redisTemplate.keys(REDIS_PATTERN);

        if (allKeys.isEmpty()) {
            return Set.of();
        }

        // Получаем все значения за один запрос
        List<String> values = redisTemplate.opsForValue().multiGet(allKeys);

        Set<String> expiredKeys = new HashSet<>();
        int index = 0;

        for (String key : allKeys) {
            String value = values.get(index++);
            if (value != null) {
                try {
                    long expiry = Long.parseLong(value);
                    log.info("difference: {}", expiry - currentTimestamp);
                    if (expiry <= currentTimestamp) {
                        expiredKeys.add(key);
                    }
                } catch (Exception e) {
                    // игнорируем
                }
            }
        }

        return expiredKeys;
    }

    /**
     * Удаляет запрос из кэша
     */
    public void removeFromCache(Long requestId) {

        String redisKey = REDIS_KEY_PREFIX + requestId;
        Boolean deleted = redisTemplate.delete(redisKey);

        if (Boolean.TRUE.equals(deleted)) {
            log.debug("Запрос {} удален из кэша", requestId);
        }
    }

    /**
     * Асинхронная обработка истекшего запроса
     */
    private void processRequestAsync(Long requestId) {

        CompletableFuture.runAsync(() -> {
            try {
                processExpiredRequest(requestId);
            } catch (Exception e) {
                log.error("Ошибка обработки запроса {}: {}", requestId, e.getMessage(), e);
                // Можно добавить retry логику или dead letter queue
            }
        });
    }

    /**
     * Обработка истекшего запроса (синхронная, в транзакции)
     */
    @Transactional
    public void processExpiredRequest(Long requestId) {

        log.info("Обработка истекшего запроса на смену email: {}", requestId);

        ChangeEmailRequest request = emailRequestRepository.findById(requestId)
                .orElseThrow(() -> {
                    log.error("Запрос {} не найден в БД", requestId);
                    return new IllegalArgumentException("Запрос не найден: " + requestId);
                });

        // Двойная проверка что запрос еще не обработан
        if (request.isCompleted()) {
            log.warn("Запрос {} уже обработан", requestId);
            return;
        }

        Instant seventyTwoHoursAgo = Instant.now().minus(72, ChronoUnit.HOURS);
        if (request.getCreatedAt().isAfter(seventyTwoHoursAgo)) {
            log.warn("Запрос {} еще не истек (создан: {})",
                    requestId, request.getCreatedAt());
            return;
        }

        // Выполняем автоматическую смену email
        changeCredentialsService.completeEmailChangeAutomatically(request);

        log.info("Запрос {} успешно обработан (автоматическая смена email)", requestId);
    }

    /**
     * Извлекает ID запроса из Redis ключа
     */
    private Long extractRequestIdFromKey(String redisKey) {

        try {
            String idStr = redisKey.substring(REDIS_KEY_PREFIX.length());
            return Long.parseLong(idStr);
        } catch (Exception e) {
            log.error("Неверный формат ключа Redis: {}", redisKey);
            return null;
        }
    }

}