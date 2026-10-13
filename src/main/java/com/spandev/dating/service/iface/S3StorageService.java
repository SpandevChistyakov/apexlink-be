package com.spandev.dating.service.iface;

import com.spandev.dating.dto.S3TransferDto;

import java.io.InputStream;

public interface S3StorageService {

    void uploadFile(S3TransferDto dto);

    void uploadFileStreamed(String bucket, String path, String fileName,
                            InputStream inputStream, long size);

    void deletePhoto(S3TransferDto dto);

    void deleteObject(String bucketName, String objectName);

    String generatePresignedUrl(String bucket, String objectName, int expirySeconds);

    void deleteUserData(String directory);

    void createBucket(String bucketName);

    boolean objectExists(String bucket, String objectName);

    String generatePresignedPutUrl(String bucket, String objectName, int expirySeconds, String contentType);

    byte[] downloadAsBytes(String bucket, String objectName);
}