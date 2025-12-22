package com.spandev.dating.service.iface;

import com.spandev.dating.dto.MinioTransferDto;

public interface MinioService {

    void createBucket(String bucketName);

    void uploadFile(MinioTransferDto dto);

    String generatePresignedUrl(String objectName, int expirySeconds);

    void evictAllPhotoUrlCache();

    void evictAllUsersPhotoMetaInfo();

}
