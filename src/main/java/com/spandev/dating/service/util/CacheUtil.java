package com.spandev.dating.service.util;

import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.service.iface.MinioService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class CacheUtil {

    private final MinioService minioService;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;


    public String generatePhotoUrl(UUID userUuid, UserPhoto photo, PhotoSize size) {

        String fileName = size.getName() + photo.getExtension();
        String objectName = userUuid + "/" + photo.getDir() + "/" + fileName;

        return minioService.generatePresignedUrl(userPhotosBucket, objectName, urlTtl);
    }
}
