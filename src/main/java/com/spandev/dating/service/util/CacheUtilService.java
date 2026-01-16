package com.spandev.dating.service.util;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.spandev.dating.constant.RedisKey.USER_FULL_PHOTO_URL_KEY;

@Service
@Slf4j
@RequiredArgsConstructor
public class CacheUtilService {

    private final RedisTemplate<String, UserPhotoUrl> redisTemplate;

    private final MinioService minioService;

    private final UserPhotoRepository photoRepository;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    public void saveToCache(UUID userUuid, UserPhotoUrl photoUrl) {

        String cacheKey = USER_FULL_PHOTO_URL_KEY + userUuid;
        redisTemplate.opsForValue().set(
                cacheKey,
                photoUrl,
                urlTtl,
                TimeUnit.SECONDS
        );
        log.debug("Сохранен в кэш для user {} на {} сек", userUuid, urlTtl);
    }

    @Transactional(readOnly = true)
    public void setPhotoUrls(User user, Map<String, Map<String, String>> photos) {

        List<UserPhoto> userPhotoList = photoRepository.getUserPhotosOrderedById(user.getId());

        for (UserPhoto photo : userPhotoList) {

            Map<String, String> photoMap = new HashMap<>();

            String view2xUrl = generatePhotoUrl(user, photo, PhotoSize.VIEW_2X);
            String view3xUrl = generatePhotoUrl(user, photo, PhotoSize.VIEW_3X);

            // имена ключей не трогать или согласовывать с фронтом
            photoMap.put("view2x", view2xUrl);
            photoMap.put("view3x", view3xUrl);
            photoMap.put("description", photo.getDescription());
            photoMap.put("avatar", photo.getDir().equals(user.getAvatar()) ? "y" : "n");

            photos.put(String.valueOf(photo.getId()), photoMap);
        }
    }

    private String generatePhotoUrl(User user, UserPhoto photo, PhotoSize size) {

        String fileName = size.getName() + photo.getExtension();
        String objectName = user.getUuidId() + "/" + photo.getDir() + "/" + fileName;

        return minioService.generatePresignedUrl(userPhotosBucket, objectName, urlTtl);
    }
}
