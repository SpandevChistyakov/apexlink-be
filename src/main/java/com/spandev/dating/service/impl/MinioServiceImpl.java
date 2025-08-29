package com.spandev.dating.service.impl;

import com.spandev.dating.dto.MinioTransferDto;
import com.spandev.dating.service.iface.MinioService;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;

@Service
@RequiredArgsConstructor
@Slf4j
public class MinioServiceImpl implements MinioService {

    private final MinioClient minioClient;

    @Override
    public HttpStatus uploadFile(MinioTransferDto dto) {

        createBucket(dto.getBucket());

//        String fileName = dto.getFileName() + dto.getExtension();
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
            return HttpStatus.OK;
        } catch (Exception e) {

            log.info("ОШИБКА! Не могу загрузить файл в MinIO. {}", e.getMessage());
            return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    @Override
    public boolean createBucket(String bucketName) {

        log.info("Хочу создать новый bucket. {}", bucketName);

        try {

            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());

            if (found) {

                log.info("Bucket уже существует. {}", bucketName);
            } else {

                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("Создал новый bucket: {}", bucketName);
            }

            return true;
        } catch (Exception e) {

            log.info("ОШИБКА! {}", e.getMessage());
            return false;
        }
    }
}
