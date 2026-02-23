package com.spandev.dating.scheduler;

import com.spandev.dating.entity.User;
import com.spandev.dating.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.spandev.dating.constant.RedisKey.LAST_SEEN_ZSET;

@Service
@Slf4j
@RequiredArgsConstructor
public class PgOnlineStatusSynchronizer {

    private final RedisTemplate<String, String> redisTemplate;

    private final UserRepository userRepository;

//    @Scheduled(fixedDelay = (115 * 60 * 1000))
    // TODO проверить, исправить
    @Scheduled(fixedDelay = (15 * 60 * 1000))
    public void pgSynchronizer() {

        try {
            long start = System.currentTimeMillis();

            long lastSeenTime = Instant.now().getEpochSecond() - 6902;
            Map<UUID, Long> usersMap = getUsersToUpdateInPg(lastSeenTime);

            log.info("Нашёл {} пользователей для обновления в PG", usersMap.size());

            if (!usersMap.isEmpty()) {
                updateLastActive(usersMap);
                log.info("Успешно обновил {} пользователей в PG", usersMap.size());
            }

            long duration = System.currentTimeMillis() - start;
            log.info("PG синхронизация завершена за {} ms", duration);

            // Метрика для мониторинга
//            metrics.recordEsSync(duration, usersToUpdate.size());

        } catch (Exception e) {
            log.error("PG синхронизация завершилась с ошибкой", e);
//            metrics.recordEsSyncError();
            // Не падаем, пробуем в следующий раз
        }
    }

    @Transactional
    private void updateLastActive(Map<UUID, Long> usersMap) {

        Set<UUID> userUuids = usersMap.keySet();
        log.info("keys: {}", userUuids);
        List<User> users = userRepository.findByUuidIdIn(userUuids);
        log.info("users found: {}", users.size());
        for (User user : users) {

            Long lastActive = usersMap.get(user.getUuidId());
            user.setLastActive(lastActive);
        }
    }

    public Map<UUID, Long> getUsersToUpdateInPg(long lastSyncTime) {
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

    @Scheduled(fixedDelay = 300000) // 5 минут
    public void cleanupOldEntries() {

        try {
            long now = Instant.now().getEpochSecond();
            long cutoff = now - 7260; // 2 часа 1 минута

            Long removed = redisTemplate.opsForZSet()
                    .removeRangeByScore(LAST_SEEN_ZSET, 0, cutoff);

            if (removed != null && removed > 0) {
                log.debug("Удалил {} объектов из ZSet", removed);
            }

            // Также можно обновить TTL всей ZSet
            redisTemplate.expire(LAST_SEEN_ZSET, 3, TimeUnit.HOURS);

        } catch (Exception e) {
            log.error("Ошибка при удалении старых объектов из ZSet", e);
        }
    }

}
