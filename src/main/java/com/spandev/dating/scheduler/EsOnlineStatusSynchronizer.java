package com.spandev.dating.scheduler;

import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.service.iface.ElasticsearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

import static com.spandev.dating.constant.RedisKey.LAST_SEEN_ZSET;

@Service
@Slf4j
@RequiredArgsConstructor
public class EsOnlineStatusSynchronizer {

    private final RedisTemplate<String, String> redisTemplate;

    private final ElasticsearchService elasticsearchService;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RecoveryStatusCache recoveryStatusCache;

    @Scheduled(fixedDelay = 120_000)
    public void esSynchronizer() {

        try {
            long start = System.currentTimeMillis();

            long lastSeenTime = Instant.now().getEpochSecond() - 122;
            Map<UUID, Long> usersToUpdate = getUsersToUpdateInEs(lastSeenTime);
            if (usersToUpdate == null) {

                log.info("Возможно Redis упал. Ничего не делаю, жду восстановления");
                return;
            }

            log.info("Нашёл {} пользователей для обновления в ES", usersToUpdate.size());

            if (!usersToUpdate.isEmpty()) {
                elasticsearchService.bulkUpdateLastSeen(usersToUpdate);
                log.info("Успешно обновил {} пользователей в ES", usersToUpdate.size());
            }

            long duration = System.currentTimeMillis() - start;
            log.info("ES синхронизация завершена за {} ms", duration);

            // Метрика для мониторинга
//            metrics.recordEsSync(duration, usersToUpdate.size());

        } catch (Exception e) {
            log.error("ES синхронизация завершилась с ошибкой", e);
//            metrics.recordEsSyncError();
            // Не падаем, пробуем в следующий раз
        }
    }

    public Map<UUID, Long> getUsersToUpdateInEs(long lastSyncTime) {

        Set<ZSetOperations.TypedTuple<String>> tuples;
        try {

            boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
            if (recoveryInProgress) return null;

            // Получаем пары (userId, score) где score = last_seen timestamp
            tuples = redisTemplate.opsForZSet()
                    .rangeByScoreWithScores(LAST_SEEN_ZSET, lastSyncTime + 1, Double.MAX_VALUE);

        } catch (Exception e) {

            log.error("ОШИБКА! Redis недоступен. Переключаю флаг восстановления в TRUE");
            recoveryRepository.setRecoveryStatus(true);
            return null;
        }

        // Конвертируем в Map<UUID, Long>
        Map<UUID, Long> result = new HashMap<>();
        try {
            assert tuples != null;
            for (ZSetOperations.TypedTuple<String> tuple : tuples) {
                UUID userId = UUID.fromString(Objects.requireNonNull(tuple.getValue()));
                Long lastSeen = Objects.requireNonNull(tuple.getScore()).longValue(); // score = timestamp
                result.put(userId, lastSeen);
            }
        } catch (Exception e) {
            // ignore
        }

        return result;
    }

}
