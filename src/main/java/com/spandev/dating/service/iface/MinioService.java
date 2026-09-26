package com.spandev.dating.service.iface;

import com.spandev.dating.dto.MinioTransferDto;

import java.io.InputStream;

public interface MinioService {

    void uploadFile(MinioTransferDto dto);

    /**
     * Загружает файл в MinIO стримом (без чтения в byte[]).
     *
     * @param bucket      имя бакета
     * @param path        путь (папка)
     * @param fileName    имя файла
     * @param inputStream поток данных
     * @param size        размер файла в байтах
     */
    void uploadFileStreamed(String bucket, String path, String fileName,
                            InputStream inputStream, long size);

    void deletePhoto(MinioTransferDto dto);

    void deleteObject(String bucketName, String objectName);

    String generatePresignedUrl(String bucket, String objectName, int expirySeconds);

    void deleteUserData(String directory);

    void createBucket(String bucketName);
}