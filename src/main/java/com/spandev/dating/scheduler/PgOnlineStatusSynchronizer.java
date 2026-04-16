package com.spandev.dating.scheduler;

import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.scheduler.util.UserScheduledUpdateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.spandev.dating.constant.RedisKey.LAST_SEEN_ZSET;

/**
 * Планировщик синхронизации статуса онлайн пользователей между Redis и PostgreSQL.
 * <p>
 * Отвечает за периодическое обновление времени последней активности пользователей
 * в PostgreSQL на основе данных из Redis. Использует SCAN для эффективной обработки
 * больших объемов данных без блокировки Redis.
 * <p>
 * Архитектура:
 * Redis хранит lastSeen с TTL 2 часа для быстрого доступа.
 * Данные о времени последней активности пользователя берутся из Redis.
 * Если в Redis таких данных нет, то для детальной страницы профиля
 * время последней активности берётся из PG, для страницы поиска из ES.
 * PostgreSQL: долговременное хранилище lastSeen для истории и резерва.
 * Синхронизация: каждые 110 минут обновляется время последней активности
 * в PG из Redis.
 * Очистка: каждые 5 минут из Redis удаляются записи старше 2 часов
 * <p>
 *
 * @author Chistyakov A.
 * @version 1.0
 * @see UserScheduledUpdateService
 * @see com.spandev.dating.constant.RedisKey#LAST_SEEN_ZSET
 * @since 2026.03.09
 */

@Service
@Slf4j
@RequiredArgsConstructor
public class PgOnlineStatusSynchronizer {

    private static final long ACTIVE_THRESHOLD_MINUTES = 110;

    private static final long ACTIVE_THRESHOLD_SECONDS = ACTIVE_THRESHOLD_MINUTES * 60;

    private static final long REDIS_CUTOFF_MINUTES = 121;

    private static final long CUTOFF_SECONDS = REDIS_CUTOFF_MINUTES * 60;

    private static final int BATCH_SIZE = 1000;

    private static final int SCAN_SIZE = 5000; // Количество элементов за один SCAN

    private final RedisTemplate<String, String> redisTemplate;

    private final UserScheduledUpdateService userUpdateService;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    /**
     * Синхронизирует пользователей из Redis в PostgreSQL.
     * <p>
     * Метод выполняется по расписанию с интервалом из конфигурации
     * (по умолчанию 110 минут). Использует SCAN для безопасного
     * перебора всех элементов ZSet без блокировки Redis.
     * <p>
     * Алгоритм работы:
     * <ol>
     *   <li>Вычисляем порог активности: текущее время - ACTIVE_THRESHOLD_SECONDS</li>
     *   <li>Сканируем все записи в Redis ZSet с помощью SCAN</li>
     *   <li>Фильтруем записи, где lastSeen > threshold (активность не более 110 минут назад)</li>
     *   <li>Группируем в батчи по BATCH_SIZE</li>
     *   <li>Обновляем PostgreSQL через сервис userUpdateService</li>
     *   <li>Логируем прогресс каждые 10000 записей</li>
     * </ol>
     * <p>
     * Особенности:
     * - Использует try-with-resources для автоматического закрытия курсора
     * - Обрабатывает ошибки парсинга UUID без прерывания всего процесса
     * - Работает с большими объемами данных (миллионы записей)
     */
    @Scheduled(fixedDelayString = "${app.pg-sync-interval:6600000}")
    public void syncActiveUsersToPg() {

        long start = System.currentTimeMillis();
        long threshold = Instant.now().getEpochSecond() - ACTIVE_THRESHOLD_SECONDS;

        long totalProcessed = 0;
        long totalActiveUsers = 0;

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) return;

        try (Cursor<ZSetOperations.TypedTuple<String>> cursor = redisTemplate.opsForZSet()
                .scan(LAST_SEEN_ZSET, ScanOptions.scanOptions()
                        .count(SCAN_SIZE)
                        .build())) {

            log.info("Начинаем SCAN синхронизацию активных пользователей (порог: {} минут)",
                    ACTIVE_THRESHOLD_MINUTES);

            Map<UUID, Long> activeUsersBatch = new HashMap<>();

            while (cursor.hasNext()) {
                ZSetOperations.TypedTuple<String> tuple = cursor.next();
                totalProcessed++;

                try {
                    long lastSeen = Objects.requireNonNull(tuple.getScore()).longValue();
                    String userIdStr = tuple.getValue();

                    if (userIdStr == null) {
                        continue;
                    }

                    // Проверяем, активен ли пользователь (lastSeen > threshold)
                    if (lastSeen > threshold) {
                        UUID userId = UUID.fromString(userIdStr);
                        activeUsersBatch.put(userId, lastSeen);

                        // Если набрали батч - сохраняем в PG
                        if (activeUsersBatch.size() >= BATCH_SIZE) {
                            updateActiveUsersInPg(activeUsersBatch);
                            totalActiveUsers += activeUsersBatch.size();
                            activeUsersBatch.clear();
                        }
                    }

                    // Логируем прогресс каждые 10000 записей
                    if (totalProcessed % 10000 == 0) {
                        log.info("Прогресс SCAN: обработано {} записей, найдено активных: {}",
                                totalProcessed, totalActiveUsers);
                    }

                } catch (IllegalArgumentException e) {
                    log.warn("Некорректный формат UUID: {}", tuple.getValue(), e);
                } catch (Exception e) {
                    log.warn("Ошибка парсинга данных из Redis: {}", tuple.getValue(), e);
                }
            }

            // Сохраняем остаток
            if (!activeUsersBatch.isEmpty()) {
                updateActiveUsersInPg(activeUsersBatch);
                totalActiveUsers += activeUsersBatch.size();
            }

            long duration = System.currentTimeMillis() - start;
            log.info("SCAN синхронизация завершена. Обработано: {} записей, найдено активных: {}, время: {} ms",
                    totalProcessed, totalActiveUsers, duration);

        } catch (Exception e) {

            log.error("Ошибка при SCAN синхронизации активных пользователей", e);
            log.error("ОШИБКА! Redis недоступен. Переключаю флаг восстановления в TRUE");
            recoveryRepository.setRecoveryStatus(true);
        }
    }

    /**
     * Обновление пачки активных пользователей в PG
     */
    private void updateActiveUsersInPg(Map<UUID, Long> activeUsers) {

        if (activeUsers.isEmpty()) return;

        try {
            userUpdateService.updateLastActive(activeUsers);
            log.debug("Обновлено {} активных пользователей в PG", activeUsers.size());
        } catch (Exception e) {
            log.error("Ошибка при обновлении пачки пользователей ({} записей)", activeUsers.size(), e);
            recoveryRepository.setRecoveryStatus(true);
        }
    }

    /**
     * Очищает устаревшие записи из Redis.
     * <p>
     * Удаляет все записи, у которых lastSeen меньше порога (cutoff).
     * Порог вычисляется как текущее время минус REDIS_CUTOFF_MINUTES.
     * <p>
     * Важно: REDIS_CUTOFF_MINUTES должно быть больше ACTIVE_THRESHOLD_MINUTES,
     * чтобы гарантировать, что все активные пользователи были синхронизированы
     * с PG до удаления из Redis.
     * <p>
     * Выполняется каждые 5 минут по умолчанию.
     */
    @Scheduled(fixedDelayString = "${app.redis-last-seen-cleanup-interval:300000}")
    public void cleanupOldEntries() {

        try {
            long now = Instant.now().getEpochSecond();
            long cutoff = now - CUTOFF_SECONDS;

            boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
            if (recoveryInProgress) return;

            Long removed = 0L;
            try {

                // Удаляем старые записи
                removed = redisTemplate.opsForZSet().removeRangeByScore(LAST_SEEN_ZSET, 0, cutoff);
            } catch (Exception e) {

                log.error("ОШИБКА! Redis недоступен. Переключаю флаг восстановления в TRUE");
                recoveryRepository.setRecoveryStatus(true);
            }


            if (removed != null && removed > 0) {
                log.info("Удалено {} устаревших записей из Redis (активность более {} минут назад)",
                        removed, REDIS_CUTOFF_MINUTES);
            }

        } catch (Exception e) {
            log.error("Ошибка при очистке Redis", e);
        }
    }

}