package com.spandev.dating.scheduler;

import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.LikeRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.scheduler.dto.DeleteLikesDto;
import com.spandev.dating.scheduler.util.SchedulerUtil;
import com.spandev.dating.service.util.CacheUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.REMOVE;
import static com.spandev.dating.constant.Constants.SET;
import static com.spandev.dating.constant.RedisKey.USER_LIKES_SET;
import static com.spandev.dating.constant.RedisKey.USER_LIKES_STATS;

@Service
@Slf4j
@RequiredArgsConstructor
public class LikesCleaner {

    private final LikeRepository likeRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final RedisTemplateRecoveryRepository recoveryRepository;
    private final SchedulerUtil schedulerUtil;
    private final RecoveryStatusCache recoveryStatusCache;
    private final CacheUtil cacheUtil;

    @Scheduled(cron = "${app.likes-cleaner-cron}")
    @Transactional
    public void cleanOldLikes() {
        // Проверяем, идет ли восстановление Redis
        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {
            log.debug("Recovery in progress, skipping likes cleanup");
            return;
        }

        // Проверяем доступность Redis
        if (!schedulerUtil.isRedisAvailable()) {
            log.debug("Redis not available, skipping likes cleanup");
            return;
        }

        Instant start = Instant.now();
        log.info("Starting cleanup of likes older than 30 days");

        Instant delPoint = Instant.now().minus(30, ChronoUnit.DAYS);
        List<DeleteLikesDto> listToDel = likeRepository.findLikesToDelete(delPoint);

        if (listToDel.isEmpty()) {
            log.debug("No old likes to delete");
            return;
        }

        // Группируем по fromUserUuid для эффективного удаления из Redis
        Map<UUID, List<UUID>> likesByUser = listToDel.stream()
                .collect(Collectors.groupingBy(
                        DeleteLikesDto::getFromUserUuid,
                        Collectors.mapping(DeleteLikesDto::getToUserUuid, Collectors.toList())
                ));

        // 1. Сначала удаляем из Redis
        int redisSuccess = 0;
        List<RedisRecoveryEntry> failedEntries = new ArrayList<>();

        for (Map.Entry<UUID, List<UUID>> entry : likesByUser.entrySet()) {
            UUID fromUserUuid = entry.getKey();
            List<UUID> toUserUuids = entry.getValue();

            boolean cleaned = cleanFromRedis(fromUserUuid, toUserUuids);
            if (cleaned) {
                redisSuccess++;
            } else {
                failedEntries.add(new RedisRecoveryEntry(fromUserUuid, toUserUuids));
            }

            // Инвалидируем кэш статистики лайков пользователя
            invalidateStatsCache(fromUserUuid);
        }

        // Если были ошибки при удалении из Redis — сохраняем в recovery и не трогаем БД
        if (!failedEntries.isEmpty()) {
            log.warn("Redis cleanup failed for {} users. Saving to recovery table, skipping DB deletion",
                    failedEntries.size());
            saveRecoveryData(failedEntries);
            recoveryRepository.setRecoveryStatus(true);
            return;
        }

        // 2. Если Redis успешно очищен — удаляем из БД
        int deletedCount = likeRepository.deleteOldLikes(delPoint);
        log.info("Deleted {} old likes from DB", deletedCount);

        long duration = ChronoUnit.SECONDS.between(start, Instant.now());
        log.info("Cleanup completed in {}s. DB: {}, Redis cleaned: {}",
                duration, deletedCount, redisSuccess);

        // TODO Нужно будет публиковать событие очистки лайков для отправки через webSocket уведомления
        //  на фронт для синхронизации блока userStats для обоих (чтобы принудительно обновить состояние компонента)
    }

    /**
     * Удаляет лайки пользователя из Redis.
     *
     * @param fromUserUuid пользователь, чьи лайки удаляем
     * @param toUserUuids  список пользователей, которым были поставлены лайки
     * @return true если операция успешна, false в случае ошибки
     */
    private boolean cleanFromRedis(UUID fromUserUuid, List<UUID> toUserUuids) {
        String cacheKey = USER_LIKES_SET + fromUserUuid;
        Object[] toDelete = toUserUuids.stream()
                .map(UUID::toString)
                .toArray();

        try {
            Long removedCount = redisTemplate.opsForSet().remove(cacheKey, toDelete);
            log.debug("Removed {} likes from Redis for user {}", removedCount, fromUserUuid);
            return true;
        } catch (Exception e) {
            log.warn("Failed to clean Redis for user {}: {}", fromUserUuid, e.getMessage());
            return false;
        }
    }

    /**
     * Инвалидирует кэш статистики лайков пользователя.
     */
    private void invalidateStatsCache(UUID userUuid) {
        String cacheKey = USER_LIKES_STATS + userUuid;
        try {
            redisTemplate.delete(cacheKey);
            log.debug("Invalidated likes stats cache for user {}", userUuid);
        } catch (Exception e) {
            // Redis может быть недоступен, статистика пересчитается при следующем запросе
            log.debug("Could not invalidate stats cache for user {}: {}", userUuid, e.getMessage());
        }
    }

    /**
     * Сохраняет неудавшиеся операции в recovery таблицу.
     */
    private void saveRecoveryData(List<RedisRecoveryEntry> entries) {
        for (RedisRecoveryEntry entry : entries) {
            for (UUID toUserUuid : entry.toUserUuids) {
                cacheUtil.saveCacheRecoveryOperation(
                        SET,
                        REMOVE,
                        USER_LIKES_SET + entry.fromUserUuid,
                        toUserUuid.toString()
                );
            }
        }
    }

    /**
     * Внутренний класс для хранения информации о неудавшихся операциях.
     */
    private record RedisRecoveryEntry(UUID fromUserUuid, List<UUID> toUserUuids) {
    }
}