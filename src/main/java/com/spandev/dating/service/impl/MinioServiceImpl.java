package com.spandev.dating.service.impl;

import com.spandev.dating.dto.MinioTransferDto;
import com.spandev.dating.exception.BucketCreateException;
import com.spandev.dating.exception.MinioStorageException;
import com.spandev.dating.exception.UrlGenerateException;
import com.spandev.dating.service.iface.MinioService;
import io.minio.*;
import io.minio.http.Method;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioServiceImpl implements MinioService {

    private final MinioClient minioClient;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Override
    public void uploadFile(MinioTransferDto dto) {

        createBucket(dto.getBucket());
        String fileName = dto.getFileName();
        log.info("Хочу загрузить файл в MinIO. Bucket: {}, FileName: {}", dto.getBucket(), fileName);

        try {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(dto.getBucket())
                            .object(dto.getPath() + "/" + fileName)
                            .stream(new ByteArrayInputStream(dto.getFileData()), dto.getFileData().length, -1)
                            .build());

            log.info("УСПЕШНО! Загрузил файл в MinIO");
        } catch (Exception e) {

            log.info("ОШИБКА! Не могу загрузить файл в MinIO. {}", e.getMessage());
            throw new MinioStorageException(e.getMessage());
        }
    }

    @Override
    public String generatePresignedUrl(String objectName, int expirySeconds) {

        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(userPhotosBucket)
                            .object(objectName)
                            .expiry(expirySeconds)
                            .build()
            );
        } catch (Exception e) {

            log.error("ОШИБКА! Не могу сгенерировать URL. {}", e.getMessage());
            throw new UrlGenerateException("ОШИБКА! Не могу сгенерировать URL. " + e.getMessage());
        }
    }

    @Override
    @CacheEvict(value = "photoUrls", allEntries = true)
    public void evictAllPhotoUrlCache() {

        log.warn("Весь кэш ссылок на фото инвалидирован!");
    }

    @Override
    @CacheEvict(value = "usersPhotoMetaInfo", allEntries = true)
    public void evictAllUsersPhotoMetaInfo() {

        log.warn("Весь кэш usersPhotoMetaInfo инвалидирован!");
    }

//    @Override
//    public Map<String, String> generateUserPhotoUrls(Long userId) {
//
//        Map<String, String> urls = new HashMap<>();
//
//        // Для каждого типа фото пользователя
//        String[] photoTypes = {"avatar", "photo1", "photo2", "photo3"};
//
//        for (String type : photoTypes) {
//            String objectPath = String.format("user-%d/%s/profile_1200.jpg",
//                    userId, type);
//
//            try {
//                // Проверяем, существует ли файл
//                minioClient.statObject(StatObjectArgs.builder()
//                        .bucket(userPhotosBucket)
//                        .object(objectPath)
//                        .build());
//
//                // Генерируем ссылку если файл существует
//                urls.put(type, generatePresignedUrl(objectPath, 30));
//            } catch (ErrorResponseException e) {
//                // Файл не существует - пропускаем
//                continue;
//            } catch (Exception e) {
//                throw new RuntimeException("Error checking file existence", e);
//            }
//        }
//
//        return urls;
//    }

    @Override
    public void createBucket(String bucketName) {

        log.info("Хочу создать новый bucket. {}", bucketName);

        try {

            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());

            if (found) {

                log.info("Bucket уже существует. {}", bucketName);
            } else {

                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("Создал новый bucket: {}", bucketName);
            }

        } catch (Exception e) {

            log.info("ОШИБКА! Не могу создать бакет {}", e.getMessage());
            throw new BucketCreateException(e.getMessage());
        }
    }
}
