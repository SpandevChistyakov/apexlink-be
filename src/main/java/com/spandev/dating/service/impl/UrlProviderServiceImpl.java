package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.PhotoDescriptionModeration;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.enums.PhotoStatus;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.exception.photo.PhotoNotFoundException;
import com.spandev.dating.exception.photo.UserHasNoPhotoException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.PhotoDescriptionModerationRepository;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.UrlProviderService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.DEFAULT_AVATAR;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Service
@Slf4j
@RequiredArgsConstructor
public class UrlProviderServiceImpl implements UrlProviderService {

    private final S3StorageService storageService;

    private final UserPhotoRepository photoRepository;

    private final UserRepository userRepository;

    private final CacheUtil cacheUtil;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RedisTemplate<String, UserPhotoUrl> userPhotoUrlRedisTemplate;

    private final HmacUtil hmacUtil;

    private final RecoveryStatusCache recoveryStatusCache;

    private final PhotoDescriptionModerationRepository descriptionModerationRepository;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

    @Value("${app.presigned-url.thumbnail-ttl}")
    private int presignedUrlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ServerResponse<UserPhotoUrl>> getUserPhotoUrls(UUID userUuid, User currentUser, String breakPoint) {

        boolean notOwner = !currentUser.getUuidId().equals(userUuid);

        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        UserPhotoUrl cachedUrl = getPhotoUrl(cacheKey);

        if (cachedUrl != null && cachedUrl.getExpiresAt() > System.currentTimeMillis()) {

            log.info("[DEBUG] CACHE HIT для user {}. photos keys={}, expiresAt={}",
                    userUuid,
                    cachedUrl.getPhotoUrls() != null ? cachedUrl.getPhotoUrls().keySet() : "null",
                    cachedUrl.getExpiresAt());

            // Для админов, модераторов данные оставляем
            if (currentUser.getAccessType().isAppUser()) {

                cutoutDataIfNotOwner(notOwner, cachedUrl);
                removeLargePhotosIfUserBlocked(notOwner, currentUser, cachedUrl);
            }

            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>()
                    .setPayload(cachedUrl)
                    .setStatus(Status.SUCCESS);

            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        log.info("[DEBUG] CACHE MISS для user {}. Собираю payload заново", userUuid);

        try {

            User user = userRepository.findByUuidId(userUuid)
                    .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с uuidId " + userUuid));

            if (user.getAvatar().equals(DEFAULT_AVATAR)) {

                log.info("[DEBUG] user {} имеет DEFAULT_AVATAR — возвращаю null payload", userUuid);
                ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>().setPayload(null).setStatus(Status.SUCCESS);
                return new ResponseEntity<>(response, HttpStatus.OK);
            }

            UserPhotoUrl photoUrl = new UserPhotoUrl();
            TreeMap<String, Map<String, String>> photos = new TreeMap<>();
            photoUrl.setPhotoUrls(photos);

            setPhotoUrls(user, photos, breakPoint);

            log.info("[DEBUG] Собран payload для user {}. photos keys={}", userUuid, photos.keySet());

            photoUrl
                    .setUserUuid(user.getUuidId())
                    .setPhotoAccessVersion(user.getPhotoAccessVersion())
                    .setExpiresAt(System.currentTimeMillis() + (urlTtl * 1000L));

            saveToCache(user.getUuidId(), photoUrl, cacheKey);

            // Для админов, модераторов данные оставляем
            if (currentUser.getAccessType().isAppUser()) {

                cutoutDataIfNotOwner(notOwner, photoUrl);
                removeLargePhotosIfUserBlocked(notOwner, currentUser, cachedUrl);
            }

            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>().setPayload(photoUrl).setStatus(Status.SUCCESS);
            return new ResponseEntity<>(response, HttpStatus.OK);
        } catch (UserNotFoundException e) {

            log.error("Не могу найти пользователя с uuidId {}", userUuid);
            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>().setStatus(Status.USER_NOT_FOUND);
            return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
        } catch (UserHasNoPhotoException e) {

            log.info("Пользователь с uuidId {} еще не загрузил фото", userUuid);
            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>().setStatus(Status.USER_HAS_NO_PHOTO);
            return new ResponseEntity<>(response, HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }

    private UserPhotoUrl getPhotoUrl(String cacheKey) {

        try {

            return userPhotoUrlRedisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {

            handleRedisUnavailable();
            return null;
        }
    }

    private void saveToCache(UUID userUuid, UserPhotoUrl photoUrl, String cacheKey) {

        try {

            userPhotoUrlRedisTemplate.opsForValue().set(
                    cacheKey,
                    photoUrl,
                    urlTtl,
                    TimeUnit.SECONDS
            );
            log.info("[DEBUG] Сохранён в кэш для user {} на {} сек. keys={}",
                    userUuid, urlTtl,
                    photoUrl.getPhotoUrls() != null ? photoUrl.getPhotoUrls().keySet() : "null");
        } catch (Exception e) {

            handleRedisUnavailable();
        }

    }

    private void handleRedisUnavailable() {

        if (!recoveryStatusCache.getRecoveryStatus()) {

            log.warn("Redis недоступен. Устанавливаю флаг восстановления в TRUE");
            recoveryRepository.setRecoveryStatus(true);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ServerResponse<String>> getHeaderAvatarUrl(User currentUser) {

        if (DEFAULT_AVATAR.equals(currentUser.getAvatar())) {

            ServerResponse<String> response = new ServerResponse<String>().setPayload(null).setStatus(Status.SUCCESS);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        UserPhoto avatar = photoRepository.findByUserAndDir(currentUser, currentUser.getAvatar()).orElseThrow();

        String headerAvaName = PhotoSize.AVATAR_HD_2X.getName() + avatar.getExtension();
        String rootDir = hmacUtil.sha256(String.valueOf(currentUser.getUuidId()));
        String obj = rootDir + "/" + avatar.getDir() + "/" + headerAvaName;
        String headerAvaUrl2x = storageService.generatePresignedUrl(userPhotosBucket, obj, urlTtl);

        ServerResponse<String> response = new ServerResponse<String>().setPayload(headerAvaUrl2x).setStatus(Status.SUCCESS);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @Override
    @Cacheable(value = "thumbnailAvatarUrl", key = "{#userUuid}")
    public String getThumbnailLink(UUID userUuid) {

        log.info("ThumbnailAvatarUrl. Cache miss for {}", userUuid);
        return getThumbnailLinkCD(userUuid);
    }

    @Override
    @Transactional(readOnly = true)
    public String getThumbnailLinkCD(UUID userUuid) {

        UserPhoto photo = photoRepository.findMainPhotoByUserUuid(userUuid).orElseThrow(PhotoNotFoundException::new);
        return cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.THUMB_DT_2X, presignedUrlTtl);
    }

    private void setPhotoUrls(User user, Map<String, Map<String, String>> photos, String breakPoint) {

        List<UserPhoto> userPhotoList = photoRepository.getUserPhotosOrderedById(user.getId());
        UUID userUuid = user.getUuidId();

        log.info("[DEBUG] setPhotoUrls: user={}, всего фото в БД={}, статусы={}",
                userUuid,
                userPhotoList.size(),
                userPhotoList.stream()
                        .map(p -> p.getId() + ":" + p.getStatus())
                        .collect(Collectors.joining(", ")));

        List<Long> photoIds = userPhotoList.stream().map(UserPhoto::getId).toList();
        List<PhotoDescriptionModeration> descriptionModerationList = descriptionModerationRepository.findByUserPhotoIdIn(photoIds);
        Map<Long, PhotoDescriptionModeration> moderationByPhotoId = descriptionModerationList.stream()
                .collect(Collectors.toMap(
                        m -> m.getUserPhoto().getId(),
                        m -> m
                ));

        for (UserPhoto photo : userPhotoList) {

            // Фото ещё не обработано → пропускаем (не показываем)
            if (photo.getStatus() != null && photo.getStatus() != PhotoStatus.PROCESSED) {
                log.info("[DEBUG] Пропускаю photoId={}, status={}", photo.getId(), photo.getStatus());
                continue;
            }

            Map<String, String> photoMap = new HashMap<>();

            String thumbnailUrl2x = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.THUMB_DT_2X, urlTtl);
            String viewUrl2x = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.VIEW_2X, urlTtl);
            String galleryUrl2x = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.GALLERY_DT_2X, urlTtl);

            if (user.getAvatar().equals(photo.getDir())) {
                String notMyProfileDt2xUrl = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.USER_PROFILE_DT_2X, urlTtl);
                String myProfileDt2xUrl = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.MY_PROFILE_DT_2X, urlTtl);

                photoMap.put("nmp2x", notMyProfileDt2xUrl);
                photoMap.put("mp2x", myProfileDt2xUrl);
                photoMap.put("dt2x", galleryUrl2x);
            }

            String photoAppealAllowed = appealAllowed(photo.getFinalStatus(), photo.getAppealStatus());
            photoMap.put("photoModerationStatus", photo.getFinalStatus().getId().toString());
            photoMap.put("photoAppealAllowed", photoAppealAllowed);

            PhotoDescriptionModeration descModeration = moderationByPhotoId.get(photo.getId());
            if (descModeration != null) {
                String descriptionAppealAllowed = appealAllowed(
                        descModeration.getFinalStatus(),
                        descModeration.getAppealStatus()
                );
                photoMap.put("description", photo.getDescription());
                photoMap.put("descModerationStatus", descModeration.getFinalStatus().getId().toString());
                photoMap.put("descriptionAppealAllowed", descriptionAppealAllowed);
            }

            photoMap.put("t2x", thumbnailUrl2x);
            photoMap.put("v2x", viewUrl2x);
            photoMap.put("ava", user.getAvatar().equals(photo.getDir()) ? "y" : "n");
            photos.put(String.valueOf(photo.getId()), photoMap);

            log.info("[DEBUG] Добавлен photoId={} в payload", photo.getId());
        }

        log.info("[DEBUG] setPhotoUrls завершён. Итого в payload: {}", photos.keySet());
    }

    private void cutoutDataIfNotOwner(boolean notOwner, UserPhotoUrl urls) {

        if (!notOwner) return;

        Iterator<Map.Entry<String, Map<String, String>>> iterator = urls.getPhotoUrls().entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Map<String, String>> entry = iterator.next();
            Map<String, String> value = entry.getValue();

            String descModerationStatus = value.get("descModerationStatus");
            String photoModerationStatus = value.get("photoModerationStatus");

            // Удаляем служебные поля
            value.remove("descModerationStatus");
            value.remove("descriptionAppealAllowed");
            value.remove("photoAppealAllowed");
            value.remove("photoModerationStatus");

            // Если фото не одобрено — удаляем всю запись
            if (!"1".equals(photoModerationStatus)) {
                iterator.remove();
                continue;
            }

            // Если описание не одобрено — удаляем описание
            if (!"1".equals(descModerationStatus)) {
                value.remove("description");
            }
        }
    }

    private String appealAllowed(FinalModerationStatus finalStatus, AppealStatus appealStatus) {

        boolean allowed = FinalModerationStatus.REJECTED.equals(finalStatus) && appealStatus == null;

        return allowed ? "1" : "0";
    }

    private void removeLargePhotosIfUserBlocked(boolean notOwner, User currentUser, UserPhotoUrl urls) {

        if (currentUser.getDeletedAt() == null || !notOwner) return;

        for (Map.Entry<String, Map<String, String>> entry : urls.getPhotoUrls().entrySet()) {

            Map<String, String> value = entry.getValue();
            if (value != null) {

                value.remove("v2x");
                value.remove("v3x");
            }
        }
    }
}