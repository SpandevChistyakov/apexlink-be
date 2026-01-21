package com.spandev.dating.service.iface;

import com.spandev.dating.dto.MinioTransferDto;

public interface MinioService {

    void createBucket(String bucketName);

    void uploadFile(MinioTransferDto dto);

    void deletePhoto(MinioTransferDto dto);

    void deleteObject(String bucket, String objName);

    String generatePresignedUrl(String bucket, String objectName, int expirySeconds);

    void deleteUserData(String directory);
}
