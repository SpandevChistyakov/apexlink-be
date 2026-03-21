package com.spandev.dating.service.util;

import com.spandev.dating.dto.like.WSLikeStatsDto;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.service.iface.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static com.spandev.dating.constant.RedisKey.USER_LIKES_STATS;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheUtil {

    private final MinioService minioService;

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Value("${app.cache.like-ttl}")
    private int likeTtl;


    public String generatePhotoUrl(UUID userUuid, UserPhoto photo, PhotoSize size, int expirySeconds) {

        String fileName = size.getName() + photo.getExtension();
        String objectName = userUuid + "/" + photo.getDir() + "/" + fileName;

        return minioService.generatePresignedUrl(userPhotosBucket, objectName, expirySeconds);
    }

    public void saveUserStatsToRedis(UUID userUuid, WSLikeStatsDto stats) {

        try {
            String key = USER_LIKES_STATS + userUuid;

            Map<String, String> likeStatsMap = Map.of(
                    "totalLikes", String.valueOf(stats.getTotalLikes()),
                    "newLikes", String.valueOf(stats.getNewLikes()),
                    "totalMutualLikes", String.valueOf(stats.getTotalMutualLikes()),
                    "newMutualLikes", String.valueOf(stats.getNewMutualLikes()),
                    "iLike", String.valueOf(stats.getILike()),
                    "updatedAt", String.valueOf(Instant.now().toEpochMilli())
            );

            redisTemplate.opsForHash().putAll(key, likeStatsMap);
            redisTemplate.expire(key, Duration.ofDays(likeTtl));

            log.debug("Статистика пользователя {} сохранена в Redis", userUuid);

        } catch (Exception e) {
            // TODO написать fallback-и - пишем во временные таблицы PG, затем восстанавливаем данные
            log.warn("Не удалось сохранить статистику в Redis для {}: {}", userUuid, e.getMessage());
        }
    }
}
