package com.spandev.dating.service.impl;

import com.spandev.dating.dto.MinioTransferDto;
import com.spandev.dating.exception.UrlGenerateException;
import com.spandev.dating.exception.minio.BucketCreateException;
import com.spandev.dating.exception.minio.MinioStorageException;
import com.spandev.dating.service.iface.MinioService;
import io.minio.*;
import io.minio.http.Method;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioServiceImpl implements MinioService {

    private final MinioClient minioClient;

//    @Value("${app.minio.user.photos.bucket}")
//    private String userPhotosBucket;
//
//    @Value("${app.minio.user.video.bucket}")
//    private String userVideoBucket;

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
    public void deletePhoto(MinioTransferDto dto) {

        String bucketName = dto.getBucket();
        String path = dto.getPath();

        log.info("Хочу удалить из MinIO. Bucket: {}, Object: {}", bucketName, path);

        try {

            // Удаление каталога (всех объектов с префиксом)
            deleteObjectsByPrefix(bucketName, path);
            log.info("УСПЕШНО! Удалил каталог из MinIO: {}", path);
        } catch (Exception e) {

            log.error("ОШИБКА! Не могу удалить из MinIO. {}", e.getMessage());
            throw new MinioStorageException(e.getMessage());
        }
    }

    /**
     * Удаление всех объектов с указанным префиксом (каталога)
     */
    private void deleteObjectsByPrefix(String bucketName, String prefix) throws Exception {

        // Добавляем слеш в конец префикса, если его нет
        if (!prefix.endsWith("/")) {
            prefix = prefix + "/";
        }

        // Получаем список всех объектов с префиксом
        Iterable<Result<Item>> results = minioClient.listObjects(
                ListObjectsArgs.builder()
                        .bucket(bucketName)
                        .prefix(prefix)
                        .recursive(true)
                        .build()
        );

        // Собираем список объектов для удаления
        List<DeleteObject> objectsToDelete = new ArrayList<>();
        for (Result<Item> result : results) {
            Item item = result.get();
            objectsToDelete.add(new DeleteObject(item.objectName()));
            log.debug("Найден объект для удаления: {}", item.objectName());
        }

        // Если есть объекты для удаления - удаляем
        if (!objectsToDelete.isEmpty()) {
            Iterable<Result<DeleteError>> deleteResults = minioClient.removeObjects(
                    RemoveObjectsArgs.builder()
                            .bucket(bucketName)
                            .objects(objectsToDelete)
                            .build()
            );

            // Проверяем ошибки удаления
            for (Result<DeleteError> deleteResult : deleteResults) {
                DeleteError error = deleteResult.get();
                if (error != null) {
                    log.warn("Ошибка при удалении объекта {}: {}", error.objectName(), error.message());
                }
            }
        } else {
            log.info("Каталог {} пуст, удалять нечего", prefix);
        }
    }

    public void deleteObject(String bucketName, String objectName) {

        log.info("Удаление объекта из MinIO. Bucket: {}, Object: {}", bucketName, objectName);

        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            log.info("УСПЕШНО! Удалил объект из MinIO: {}", objectName);
        } catch (Exception e) {
            log.error("ОШИБКА! Не могу удалить объект {} из MinIO: {}", objectName, e.getMessage());
            throw new MinioStorageException("Ошибка удаления объекта: " + e.getMessage());
        }
    }

    // Дополнительно: метод для удаления только каталога (без файла)
    public void deleteDirectory(String bucketName, String directoryPath) {

        MinioTransferDto dto = new MinioTransferDto();
        dto.setBucket(bucketName);
        dto.setPath(directoryPath);
        // fileName оставляем пустым, чтобы обозначить удаление каталога
        deletePhoto(dto);
    }

    @Override
    public String generatePresignedUrl(String bucket, String objectName, int expirySeconds) {

        try {
            return minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucket)
                            .object(objectName)
                            .expiry(expirySeconds)
                            .build()
            );
        } catch (Exception e) {

            log.error("ОШИБКА! Не могу сгенерировать URL. {}", e.getMessage());
            throw new UrlGenerateException("ОШИБКА! Не могу сгенерировать URL. " + e.getMessage());
        }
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
