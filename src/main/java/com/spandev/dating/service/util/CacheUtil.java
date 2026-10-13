package com.spandev.dating.service.util;

import com.spandev.dating.dto.messages.EmojiDto;
import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.dto.view.ViewStatsDto;
import com.spandev.dating.entity.MessageReaction;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.entity.cacheRecovery.RedisTemplateRecovery;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.MessageReactionRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.service.iface.S3StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.DELETE;
import static com.spandev.dating.constant.Constants.HASH;
import static com.spandev.dating.constant.RedisKey.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheUtil {

    private final S3StorageService storageService;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RedisTemplate<String, String> redisTemplate;

    private final HmacUtil hmacUtil;

    private final RecoveryStatusCache recoveryStatusCache;

    private final MapperUtil mapperUtil;

    private final MessageReactionRepository reactionRepository;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Value("${app.cache.guest-stats-ttl}")
    private int guestStatsTtl;

    @Value("${app.cache.fields-moderation-ttl}")
    private int fieldsModerationTtl;

    @Cacheable(value = "messageReactionMap", key = "#clientMessageId", cacheManager = "stringListCacheManager")
    public List<EmojiDto> buildReactionMap(UUID clientMessageId) {

        log.info("Cache miss for clientMessageId: {}", clientMessageId);
        return fetchEmojiFromDB(clientMessageId);
    }

    @Transactional(readOnly = true)
    public List<EmojiDto> fetchEmojiFromDB(UUID clientMessageId) {

        List<MessageReaction> reactions =
                reactionRepository.findAllByUsersAndClientMessageId(clientMessageId);

        return reactions.stream().map(e ->
                new EmojiDto()
                        .setId(e.getId())
                        .setEmoji(e.getEmoji())
        ).toList();
    }

    public String generatePhotoUrl(UUID userUuid, UserPhoto photo, PhotoSize size, int expirySeconds) {

        return genUrl(userUuid, photo, size, expirySeconds, photo.getExtension());
    }

    public String generateBlurredPhotoUrl(UUID userUuid, UserPhoto photo, PhotoSize size, int expirySeconds) {

        return genUrl(userUuid, photo, size, expirySeconds, "jpg");
    }

    private String genUrl(UUID userUuid, UserPhoto photo, PhotoSize size, int expirySeconds, String extension) {

        String rootDir = hmacUtil.sha256(String.valueOf(userUuid));
        String fileName = size.getName() + extension;
        String objectName = rootDir + "/" + photo.getDir() + "/" + fileName;

        return storageService.generatePresignedUrl(userPhotosBucket, objectName, expirySeconds);
    }

    public String genGalleryUrl(UUID userUuid, String dir, PhotoSize size, int expirySeconds) {

        String rootDir = hmacUtil.sha256(String.valueOf(userUuid));
        String fileName = size.getName() + "webp";
        String objectName = rootDir + "/" + dir + "/" + fileName;

        return storageService.generatePresignedUrl(userPhotosBucket, objectName, expirySeconds);
    }

    public void saveViewStatsToRedis(UUID userUuid, ViewStatsDto stats) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) return;

        try {

            String key = USER_VIEWS_STATS + userUuid;

            Map<String, String> viewStatsMap = Map.of(
                    "totalViews", String.valueOf(stats.getTotalViews()),
                    "newViews", String.valueOf(stats.getNewViews())
            );

            redisTemplate.opsForHash().putAll(key, viewStatsMap);
            redisTemplate.expire(key, Duration.ofSeconds(guestStatsTtl));

            log.debug("View stats cached in redis. UserUuid {}", userUuid);

        } catch (Exception e) {

            log.warn("Failed to cache view stats for userUuid {}: {}", userUuid, e.getMessage());
            recoveryRepository.setRecoveryStatus(true);
        }
    }

    public void saveFieldsModerationStatsToRedis(UUID userUuid, FieldModerationStatsDto stats) {

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) return;

        try {

            String key = FIELDS_MODERATION_STATS + userUuid;
            String value = mapperUtil.objToJsonString(stats);

            redisTemplate.opsForValue().set(key, value);
            redisTemplate.expire(key, Duration.ofSeconds(fieldsModerationTtl));

            log.debug("FieldModerationStats cached in redis. UserUuid {}", userUuid);

        } catch (Exception e) {

            log.warn("Failed to cache FieldModerationStats for userUuid {}: {}", userUuid, e.getMessage());
            recoveryRepository.setRecoveryStatus(true);
        }
    }

    @CacheEvict(value = "videos", key = "{#userUuid}")
    public void evictVideoCache(UUID userUuid) {

        log.debug("Кэш видео инвалидирован для UUID: {}", userUuid);
    }

    @CacheEvict(value = "ticketMessagesCnt", key = "{#userUuid}")
    public void evictTicketMessagesCntCache(UUID userUuid) {

        log.debug("Кэш ticketMessagesCnt инвалидирован для UUID: {}", userUuid);
    }

    @CacheEvict(value = "notificationsCnt", key = "{#userUuid}")
    public void evictNotificationsCntCache(UUID userUuid) {

        log.debug("Кэш notificationsCnt инвалидирован для UUID: {}", userUuid);
    }

    @CacheEvict(value = "thumbnailAvatarUrl", key = "{#userUuid}")
    public void evictThumbnailUrlCache(UUID userUuid) {

        log.debug("Кэш thumbnailAvatarUrl инвалидирован для UUID: {}", userUuid);
    }

    @CacheEvict(value = USER_GALLERY_URLS, key = "{#userUuid}")
    public void evictUserGalleryUrlCache(UUID userUuid) {

        log.debug("Кэш userGalleryUrls инвалидирован для UUID: {}", userUuid);
    }

    @CacheEvict(value = "profiles", key = "#uuid")
    public void evictProfileCache(UUID uuid) {

        log.debug("Кэш профиля инвалидирован для UUID: {}", uuid);
    }

    @CacheEvict(value = "globalSoundSettings", key = "#uuid")
    public void evictSoundSettingsCache(UUID uuid) {

        log.debug("Кэш глобального звука инвалидирован для UUID: {}", uuid);
    }

    @CacheEvict(value = "messageReactionMap", key = "#messageClientId", cacheManager = "stringListCacheManager")
    public void evictMessageReactionCache(UUID messageClientId) {

        log.debug("Кэш реакции на сообщение с messageClientId {} инвалидирован", messageClientId);
    }

    @CacheEvict(value = "profiles", allEntries = true)
    public void evictAllProfilesCache() {

        log.debug("Весь кэш профилей инвалидирован!");
    }

    @CacheEvict(value = "cityValidation", allEntries = true)
    public void evictAllCityValidationCache() {

        log.debug("Кэш городов (валидация) инвалидирован!");
    }

    @CacheEvict(value = "citySearch", allEntries = true)
    public void evictAllCitySearchCache() {

        log.debug("Кэш городов (поиск) инвалидирован!");
    }

    @CacheEvict(value = "interactionUrls", key = "{#user.getAvatar()}")
    public void evictPreviewGalleryUrls(User user) {

        log.debug("Кэш interactionUrls инвалидирован для UUID: {}", user.getUuidId());
    }

    @CacheEvict(value = "interactionBlurredUrls", key = "{#user.getAvatar()}")
    public void evictBlurredGalleryUrls(User user) {

        log.debug("Кэш interactionBlurredUrls инвалидирован для UUID: {}", user.getUuidId());
    }

    @CacheEvict(value = "interactionUrls", key = "{#avatar}")
    public void evictPreviewGalleryUrls(String avatar) {

        log.debug("Кэш interactionUrls инвалидирован по avatar: {}", avatar);
    }

    public void saveCacheRecoveryOperation(String opsFor, String operation, String cacheKey, String value) {

        RedisTemplateRecovery recovery = new RedisTemplateRecovery()
                .setOpsFor(opsFor)
                .setOperation(operation)
                .setCacheKey(cacheKey)
                .setCacheValue(value);

        recoveryRepository.save(recovery);
        log.debug("Сохранил redis операцию. opsFor: {}, operation: {}, key: {}, value: {}", opsFor, operation, cacheKey, value);
    }

    public void setRecoveryFlagAndSave(String opsFor, String operation, String cacheKey, String cacheValue) {

        log.warn("Redis недоступен. Устанавливаю флаг восстановления в TRUE, пишу в таблицу RedisTemplateRecovery");
        recoveryRepository.setRecoveryStatus(true);
        saveCacheRecoveryOperation(opsFor, operation, cacheKey, cacheValue);
    }

    public void clearUserViewCache(UUID profileOwnerUuid) {

        String cacheKey = USER_VIEWS_STATS + profileOwnerUuid;

        boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
        if (recoveryInProgress) {

            log.debug("Recovery in progress. Saving cache invalidation to pending");
            saveCacheRecoveryOperation(HASH, DELETE, cacheKey, "all");
        } else {

            try {

                redisTemplate.delete(cacheKey);
                log.debug("View cache invalidated for user {}", profileOwnerUuid);
            } catch (Exception e) {

                log.warn("Redis unavailable. Saving cache invalidation to pending");
                saveCacheRecoveryOperation(HASH, DELETE, cacheKey, "all");
                recoveryRepository.setRecoveryStatus(true);
            }
        }
    }
}
