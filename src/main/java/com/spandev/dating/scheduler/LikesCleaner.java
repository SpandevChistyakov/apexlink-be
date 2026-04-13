package com.spandev.dating.scheduler;

import com.spandev.dating.repository.LikeRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.scheduler.dto.DeleteLikesDto;
import com.spandev.dating.scheduler.util.SchedulerUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.RedisKey.USER_LIKES_SET;

@Service
@Slf4j
@RequiredArgsConstructor
public class LikesCleaner {

    private final LikeRepository likeRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final SchedulerUtil schedulerUtil;

    @Scheduled(cron = "0 30 5 * * *")
    @Transactional
    public void cleanOldLikes() {

        boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
        if (recoveryInProgress) return;

        if (!schedulerUtil.isRedisAvailable()) return;

        Instant start = Instant.now();
        log.info("Начинаю очистку лайков старше 30 дней");

        Instant delPoint = Instant.now().minus(30, ChronoUnit.DAYS);
        List<DeleteLikesDto> listToDel = likeRepository.findLikesToDelete(delPoint);

        if (listToDel.isEmpty()) {
            log.info("Нет лайков для удаления");
            return;
        }

        // Группируем для Redis
        Map<UUID, List<UUID>> likesByUser = listToDel.stream()
                .collect(Collectors.groupingBy(
                        DeleteLikesDto::getFromUserUuid,
                        Collectors.mapping(DeleteLikesDto::getToUserUuid, Collectors.toList())
                ));

        // Удаляем из Redis
        int redisSuccess = 0;
        boolean redisCleanSuccess = true;
        for (Map.Entry<UUID, List<UUID>> entry : likesByUser.entrySet()) {

            if (!cleanFromRedis(entry.getKey(), entry.getValue())) {
                redisCleanSuccess = false;
                break;
            }

            redisSuccess++;
        }

        if (redisCleanSuccess) {

            // Удаляем из БД
            int deletedCount = likeRepository.deleteOldLikes(delPoint);
            log.info("Из базы удалено лайков: {}", deletedCount);

            long duration = ChronoUnit.SECONDS.between(start, Instant.now());
            log.info("Очистка завершена за {} сек. БД: {}, Redis успешно: {}",
                    duration, deletedCount, redisSuccess);
        }
    }

    private boolean cleanFromRedis(UUID fromUserUuid, List<UUID> toUserUuids) {

        String cacheKey = USER_LIKES_SET + fromUserUuid;

        Object[] toDelete = toUserUuids.stream()
                .map(UUID::toString)
                .toArray();

        try {

            Long removedCount = redisTemplate.opsForSet().remove(cacheKey, toDelete);
            log.debug("Из кеша пользователя {} удалено {} лайков", fromUserUuid, removedCount);
            return true;
        } catch (Exception e) {

            log.warn("Redis unavailable during likes cleanup. Setting recovery flag");
            recoveryRepository.setRecoveryStatus(true);
            return false;
        }

    }
}