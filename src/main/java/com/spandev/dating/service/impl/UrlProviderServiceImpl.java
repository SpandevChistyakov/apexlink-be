package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.exception.photo.UserHasNoPhotoException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UrlProviderService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Service
@Slf4j
@RequiredArgsConstructor
public class UrlProviderServiceImpl implements UrlProviderService {

    private final MinioService minioService;

    private final UserPhotoRepository photoRepository;

    private final UserRepository userRepository;

    private final CacheUtil cacheUtil;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final RedisTemplate<String, UserPhotoUrl> userPhotoUrlRedisTemplate;

    private final HmacUtil hmacUtil;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ServerResponse<UserPhotoUrl>> getUserPhotoUrls(UUID userUuid, User currentUser, String breakPoint) {

        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        UserPhotoUrl cachedUrl = getPhotoUrl(cacheKey);

        if (cachedUrl != null && cachedUrl.getExpiresAt() > System.currentTimeMillis()) {

            log.info("Cache hit для PhotoUrls пользователя {}", userUuid);
            ServerResponse<UserPhotoUrl> response = new ServerResponse<UserPhotoUrl>()
                    .setPayload(cachedUrl)
                    .setStatus(Status.SUCCESS);

            return new ResponseEntity<>(response, HttpStatus.OK);
        }

        try {

            User user = userRepository.findByUuidId(userUuid)
                    .orElseThrow(() -> new UserNotFoundException("Не могу найти пользователя с uuidId " + userUuid));

            if (user.getAvatar().equals("default")) {

                throw new UserHasNoPhotoException("Пользователь еще не загрузил фото");
            }

            UserPhotoUrl photoUrl = new UserPhotoUrl();
            TreeMap<String, Map<String, String>> photos = new TreeMap<>();
            photoUrl.setPhotoUrls(photos);

            setPhotoUrls(user, photos, breakPoint);

            photoUrl
                    .setUserUuid(user.getUuidId())
                    .setPhotoAccessVersion(user.getPhotoAccessVersion())
                    .setExpiresAt(System.currentTimeMillis() + (urlTtl * 1000L));

            saveToCache(user.getUuidId(), photoUrl, cacheKey);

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

        boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
        if (recoveryInProgress) return null;

        try {

            return userPhotoUrlRedisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {

            handleRedisUnavailable();

            return null;
        }
    }

    private void saveToCache(UUID userUuid, UserPhotoUrl photoUrl, String cacheKey) {

        boolean recoveryInProgress = recoveryRepository.getRecoveryStatus();
        if (recoveryInProgress) return;

        try {

            userPhotoUrlRedisTemplate.opsForValue().set(
                    cacheKey,
                    photoUrl,
                    urlTtl,
                    TimeUnit.SECONDS
            );
            log.debug("Сохранен в кэш для user {} на {} сек", userUuid, urlTtl);
        } catch (Exception e) {

            handleRedisUnavailable();
        }

    }

    private void handleRedisUnavailable() {

        log.warn("Ошибка! Redis недоступен. Устанавливаю флаг восстановления в TRUE");
        recoveryRepository.setRecoveryStatus(true);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ServerResponse<String>> getHeaderAvatarUrl(User currentUser) {

        UserPhoto avatar = photoRepository.findByUserAndDir(currentUser, currentUser.getAvatar()).orElseThrow();

        String headerAvaName = PhotoSize.AVATAR_HD_2X.getName() + avatar.getExtension();
        String rootDir = hmacUtil.hmacForDefault(String.valueOf(currentUser.getUuidId()));
        String obj = rootDir + "/" + avatar.getDir() + "/" + headerAvaName;
        String headerAvaUrl2x = minioService.generatePresignedUrl(userPhotosBucket, obj, urlTtl);

        ServerResponse<String> response = new ServerResponse<String>().setPayload(headerAvaUrl2x).setStatus(Status.SUCCESS);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private void setPhotoUrls(User user, Map<String, Map<String, String>> photos, String breakPoint) {

        // на мобилке нет миниатюр на главной странице профиля
        if (breakPoint.equals("mobile")) {

        } else {

            List<UserPhoto> userPhotoList = photoRepository.getUserPhotosOrderedById(user.getId());
            UUID userUuid = user.getUuidId();

            for (UserPhoto photo : userPhotoList) {

                Map<String, String> photoMap = new HashMap<>();

                String thumbnailUrl2x = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.THUMB_DT_2X, urlTtl);
                String thumbnailUrl3x = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.THUMB_DT_3X, urlTtl);

                String viewUrl2x = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.VIEW_2X, urlTtl);
                String viewUrl3x = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.VIEW_3X, urlTtl);

                if (user.getAvatar().equals(photo.getDir())) {

                    String notMyProfileDt2xUrl = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.USER_PROFILE_DT_2X, urlTtl);
                    String notMyProfileDt3xUrl = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.USER_PROFILE_DT_3X, urlTtl);

                    String myProfileDt2xUrl = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.MY_PROFILE_DT_2X, urlTtl);
                    String myProfileDt3xUrl = cacheUtil.generatePhotoUrl(userUuid, photo, PhotoSize.MY_PROFILE_DT_3X, urlTtl);

                    photoMap.put("nmp2x", notMyProfileDt2xUrl);
                    photoMap.put("nmp3x", notMyProfileDt3xUrl);

                    photoMap.put("mp2x", myProfileDt2xUrl);
                    photoMap.put("mp3x", myProfileDt3xUrl);
                }

                photoMap.put("t2x", thumbnailUrl2x);
                photoMap.put("t3x", thumbnailUrl3x);
                photoMap.put("v2x", viewUrl2x);
                photoMap.put("v3x", viewUrl3x);
                photoMap.put("description", photo.getDescription());
                photoMap.put("ava", user.getAvatar().equals(photo.getDir()) ? "y" : "n");
                photos.put(String.valueOf(photo.getId()), photoMap);
            }
        }
    }

}
