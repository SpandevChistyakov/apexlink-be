package com.spandev.dating.service.impl;

import com.spandev.dating.dto.MinioTransferDto;
import com.spandev.dating.exception.UrlGenerateException;
import com.spandev.dating.exception.minio.BucketCreateException;
import com.spandev.dating.exception.minio.MinioStorageException;
import com.spandev.dating.service.iface.MinioService;
import io.minio.*;
import io.minio.errors.ErrorResponseException;
import io.minio.http.Method;
import io.minio.messages.DeleteError;
import io.minio.messages.DeleteObject;
import io.minio.messages.Item;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioServiceImpl implements MinioService {

    private final MinioClient minioClient;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Value("${app.minio.user.videos.bucket}")
    private String userVideoBucket;

    @Override
    public void uploadFileStreamed(String bucket, String path, String fileName,
                                   InputStream inputStream, long size) {

        createBucket(bucket);
        log.info("Загружаю файл в MinIO стримом. Bucket: {}, FileName: {}, Size: {}",
                bucket, fileName, size);

        try {
            String objectName = path.endsWith("/")
                    ? path + fileName
                    : path + "/" + fileName;

            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucket)
                            .object(objectName)
                            .stream(inputStream, size, -1)   // ← стрим, не byte[]
                            .build());

            log.info("УСПЕШНО! Файл загружен в MinIO: {}", objectName);
        } catch (Exception e) {
            log.error("ОШИБКА! Не могу загрузить файл в MinIO: {}", e.getMessage(), e);
            throw new MinioStorageException(e.getMessage());
        }
    }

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

    private void deleteDirectory(String bucketName, String directoryPath) {

        log.info("Удаление каталога из MinIO. Bucket: {}, Directory: {}", bucketName, directoryPath);

        if (bucketName == null || bucketName.isBlank()) {
            log.error("Имя bucket не может быть null или пустым");
            throw new MinioStorageException("Имя bucket не может быть null или пустым");
        }

        if (directoryPath == null || directoryPath.isBlank()) {
            log.error("Путь к каталогу не может быть null или пустым");
            throw new MinioStorageException("Путь к каталогу не может быть null или пустым");
        }

        try {

            String normalizedPath = directoryPath.endsWith("/") ? directoryPath : directoryPath + "/";

            // Получаем список всех объектов в каталоге и его подкаталогах
            List<String> objectsToDelete = new ArrayList<>();

            try {
                Iterable<Result<Item>> results = minioClient.listObjects(
                        ListObjectsArgs.builder()
                                .bucket(bucketName)
                                .prefix(normalizedPath)
                                .recursive(true)
                                .build()
                );

                // Собираем список всех объектов для удаления
                for (Result<Item> result : results) {
                    Item item = result.get();
                    objectsToDelete.add(item.objectName());
                    log.debug("Найден объект для удаления: {}", item.objectName());
                }
            } catch (ErrorResponseException e) {
                // Bucket может не существовать - это нормально, просто логируем
                if ("NoSuchBucket".equals(e.errorResponse().code())) {
                    log.info("Bucket {} не существует, удалять нечего", bucketName);
                    return; // Прекращаем выполнение, так как bucket не существует
                }
                throw e; // Перебрасываем другие ошибки
            }

            // Если есть объекты для удаления
            if (!objectsToDelete.isEmpty()) {
                log.info("Найдено {} объектов для удаления в каталоге {}", objectsToDelete.size(), normalizedPath);

                // Преобразуем в список DeleteObject
                List<DeleteObject> deleteObjects = objectsToDelete.stream()
                        .map(DeleteObject::new)
                        .toList();

                // Удаляем все объекты
                Iterable<Result<DeleteError>> deleteResults = minioClient.removeObjects(
                        RemoveObjectsArgs.builder()
                                .bucket(bucketName)
                                .objects(deleteObjects)
                                .build()
                );

                for (Result<DeleteError> deleteResult : deleteResults) {
                    DeleteError error = deleteResult.get();
                    if (error != null) {
                        log.warn("Ошибка при удалении объекта {}: {}", error.objectName(), error.message());
                    }
                }

                log.info("УСПЕШНО! Удалил каталог и все его содержимое: {}", normalizedPath);
            } else {
                // Проверяем, существует ли bucket
                try {
                    boolean bucketExists = minioClient.bucketExists(
                            BucketExistsArgs.builder().bucket(bucketName).build()
                    );

                    if (!bucketExists) {
                        log.info("Bucket {} не существует, удалять нечего", bucketName);
                        return;
                    }

                    log.info("Каталог {} пуст или не существует в bucket {}", normalizedPath, bucketName);
                } catch (Exception e) {
                    log.warn("Не удалось проверить существование bucket {}: {}", bucketName, e.getMessage());
                }
            }

        } catch (Exception e) {

            String errorMessage = e.getMessage() != null ? e.getMessage() : "Причина не указана";
            log.error("ОШИБКА! Не могу удалить каталог {} из MinIO (Bucket: {}): {}",
                    directoryPath, bucketName, errorMessage);
            throw new MinioStorageException("Ошибка удаления каталога: " + errorMessage);
        }
    }

    @Override
    public void deleteUserData(String directory) {

        deleteDirectory(userPhotosBucket, directory);
        deleteDirectory(userVideoBucket, directory);
    }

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
