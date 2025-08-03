package com.spandev.dating.service.iface;

import com.spandev.dating.dto.MinioTransferDto;
import org.springframework.http.HttpStatus;

public interface MinioService {

    boolean createBucket(String bucketName);

    HttpStatus uploadFile(MinioTransferDto dto);
}
