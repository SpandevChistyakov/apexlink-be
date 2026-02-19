package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.exception.UserHasNoPhotoException;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UrlProviderService;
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

    private final RedisTemplate<String, UserPhotoUrl> userPhotoUrlRedisTemplate;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ServerResponse<UserPhotoUrl>> getUserPhotoUrls(UUID userUuid, User currentUser, String breakPoint) {

        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        UserPhotoUrl cachedUrl = userPhotoUrlRedisTemplate.opsForValue().get(cacheKey);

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

            if (currentUser.getUuidId().equals(userUuid)) {

                photoUrl.setPhotoAccessVersion(user.getPhotoAccessVersion());
            }

            photoUrl
                    .setUserUuid(user.getUuidId())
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

    private void saveToCache(UUID userUuid, UserPhotoUrl photoUrl, String cacheKey) {

        userPhotoUrlRedisTemplate.opsForValue().set(
                cacheKey,
                photoUrl,
                urlTtl,
                TimeUnit.SECONDS
        );
        log.debug("Сохранен в кэш для user {} на {} сек", userUuid, urlTtl);
    }

    @Override
    @Transactional(readOnly = true)
    public ResponseEntity<ServerResponse<String>> getHeaderAvatarUrl(User currentUser) {

        UserPhoto avatar = photoRepository.findByUserAndDir(currentUser, currentUser.getAvatar()).orElseThrow();

        String headerAvaName = PhotoSize.AVATAR_HD_2X.getName() + avatar.getExtension();
        String obj = currentUser.getUuidId() + "/" + avatar.getDir() + "/" + headerAvaName;
        String headerAvaUrl2x = minioService.generatePresignedUrl(userPhotosBucket, obj, urlTtl);

        ServerResponse<String> response = new ServerResponse<String>().setPayload(headerAvaUrl2x).setStatus(Status.SUCCESS);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    private void setPhotoUrls(User user, Map<String, Map<String, String>> photos, String breakPoint) {

        // на мобилке нет миниатюр на главной странице профиля
        if (breakPoint.equals("mobile")) {

        } else {

            List<UserPhoto> userPhotoList = photoRepository.getUserPhotosOrderedById(user.getId());

            for (UserPhoto photo : userPhotoList) {

                Map<String, String> photoMap = new HashMap<>();

                String thumbnailUrl2x = generatePhotoUrl(user, photo, PhotoSize.THUMB_DT_2X);
                String thumbnailUrl3x = generatePhotoUrl(user, photo, PhotoSize.THUMB_DT_3X);

                String viewUrl2x = generatePhotoUrl(user, photo, PhotoSize.VIEW_2X);
                String viewUrl3x = generatePhotoUrl(user, photo, PhotoSize.VIEW_3X);

                // имена ключей не трогать или согласовывать с фронтом
                if (user.getAvatar().equals(photo.getDir())) {

                    String notMyProfileDt2xUrl = generatePhotoUrl(user, photo, PhotoSize.USER_PROFILE_DT_2X);
                    String notMyProfileDt3xUrl = generatePhotoUrl(user, photo, PhotoSize.USER_PROFILE_DT_3X);

                    String myProfileDt2xUrl = generatePhotoUrl(user, photo, PhotoSize.MY_PROFILE_DT_2X);
                    String myProfileDt3xUrl = generatePhotoUrl(user, photo, PhotoSize.MY_PROFILE_DT_3X);

                    photoMap.put("nmp2x", notMyProfileDt2xUrl);
                    photoMap.put("nmp3x", notMyProfileDt3xUrl);

                    photoMap.put("mp2x", myProfileDt2xUrl);
                    photoMap.put("mp3x", myProfileDt3xUrl);
                }
                log.info("Created link {} min ============= {}", urlTtl, thumbnailUrl2x);
                photoMap.put("t2x", thumbnailUrl2x);
                photoMap.put("t3x", thumbnailUrl3x);
                photoMap.put("v2x", viewUrl2x);
                photoMap.put("v3x", viewUrl3x);
                photoMap.put("desc", photo.getDescription());
                photoMap.put("ava", user.getAvatar().equals(photo.getDir()) ? "y" : "n");
                photos.put(String.valueOf(photo.getId()), photoMap);
            }
        }
    }

    private String generatePhotoUrl(User user, UserPhoto photo, PhotoSize size) {

        String fileName = size.getName() + photo.getExtension();
        String objectName = user.getUuidId() + "/" + photo.getDir() + "/" + fileName;

        return minioService.generatePresignedUrl(userPhotosBucket, objectName, urlTtl);
    }

}
