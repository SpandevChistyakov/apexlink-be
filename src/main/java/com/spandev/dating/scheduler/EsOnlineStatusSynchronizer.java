package com.spandev.dating.scheduler;

import com.spandev.dating.service.iface.ElasticsearchService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static com.spandev.dating.constant.RedisKey.LAST_SEEN_ZSET;

@Service
@Slf4j
@RequiredArgsConstructor
public class EsOnlineStatusSynchronizer {

    private final RedisTemplate<String, String> redisTemplate;

    private final ElasticsearchService elasticsearchService;

    @Scheduled(fixedDelay = 120000)
    public void esSynchronizer() {
        try {
            long start = System.currentTimeMillis();

            long lastSeenTime = Instant.now().getEpochSecond() - 122;
            Map<UUID, Long> usersToUpdate = getUsersToUpdateInEs(lastSeenTime);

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
        // Получаем пары (userId, score) где score = last_seen timestamp
        Set<ZSetOperations.TypedTuple<String>> tuples = redisTemplate.opsForZSet()
                .rangeByScoreWithScores(LAST_SEEN_ZSET, lastSyncTime + 1, Double.MAX_VALUE);

        // Конвертируем в Map<UUID, Long>
        Map<UUID, Long> result = new HashMap<>();
        try {
            for (ZSetOperations.TypedTuple<String> tuple : tuples) {
                UUID userId = UUID.fromString(tuple.getValue());
                Long lastSeen = tuple.getScore().longValue(); // score = timestamp
                result.put(userId, lastSeen);
            }
        } catch (Exception e) {
            // ignore
        }

        return result;
    }

}
