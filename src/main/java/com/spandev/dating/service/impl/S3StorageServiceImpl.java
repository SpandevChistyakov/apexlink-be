package com.spandev.dating.service.impl;

import com.spandev.dating.dto.S3TransferDto;
import com.spandev.dating.exception.UrlGenerateException;
import com.spandev.dating.exception.minio.BucketCreateException;
import com.spandev.dating.exception.minio.MinioStorageException;
import com.spandev.dating.service.iface.S3StorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.io.InputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class S3StorageServiceImpl implements S3StorageService {

    private final S3Client s3Client;

    private final S3Presigner s3Presigner;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Value("${app.minio.user.videos.bucket}")
    private String userVideoBucket;

    // ==================== PUT ====================

    @Override
    public void uploadFile(S3TransferDto dto) {

        createBucketIfMissing(dto.getBucket());
        String objectName = buildObjectName(dto.getPath(), dto.getFileName());
        log.info("Uploading to S3. Bucket: {}, Object: {}, size: {}",
                dto.getBucket(), objectName, dto.getFileData().length);

        try {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(dto.getBucket())
                            .key(objectName)
                            .build(),
                    RequestBody.fromBytes(dto.getFileData()));
            log.info("Uploaded to S3: {}/{}", dto.getBucket(), objectName);
        } catch (S3Exception e) {
            log.error("Failed to upload to S3: {}", e.getMessage(), e);
            throw new MinioStorageException(e.getMessage());
        }
    }

    @Override
    public void uploadFileStreamed(String bucket, String path, String fileName,
                                   InputStream inputStream, long size) {

        createBucketIfMissing(bucket);
        String objectName = buildObjectName(path, fileName);
        log.info("Uploading to S3 (streamed). Bucket: {}, Object: {}, size: {}",
                bucket, objectName, size);

        try {
            s3Client.putObject(
                    PutObjectRequest.builder()
                            .bucket(bucket)
                            .key(objectName)
                            .build(),
                    RequestBody.fromInputStream(inputStream, size));
            log.info("Uploaded to S3 (streamed): {}/{}", bucket, objectName);
        } catch (S3Exception e) {
            log.error("Failed to upload streamed to S3: {}", e.getMessage(), e);
            throw new MinioStorageException(e.getMessage());
        }
    }

    // ==================== PRESIGNED URL (GET) ====================

    @Override
    public String generatePresignedUrl(String bucket, String objectName, int expirySeconds) {

        try {
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectName)
                    .build();

            GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofSeconds(expirySeconds))
                    .getObjectRequest(getObjectRequest)
                    .build();

            PresignedGetObjectRequest presigned = s3Presigner.presignGetObject(presignRequest);
            log.info("presigned.url().toString() {}", presigned.url().toString());
            return presigned.url().toString();
        } catch (Exception e) {
            log.error("Failed to generate presigned URL: {}", e.getMessage(), e);
            throw new UrlGenerateException("Failed to generate presigned URL: " + e.getMessage());
        }
    }

    // ==================== DELETE ====================

    @Override
    public void deletePhoto(S3TransferDto dto) {

        String prefix = dto.getPath();
        log.info("Deleting all objects by prefix. Bucket: {}, Prefix: {}", dto.getBucket(), prefix);
        deleteObjectsByPrefix(dto.getBucket(), prefix);
    }

    @Override
    public void deleteObject(String bucketName, String objectName) {

        log.info("Deleting object. Bucket: {}, Object: {}", bucketName, objectName);
        try {
            s3Client.deleteObject(
                    DeleteObjectRequest.builder()
                            .bucket(bucketName)
                            .key(objectName)
                            .build());
        } catch (S3Exception e) {
            log.error("Failed to delete object: {}", e.getMessage(), e);
            throw new MinioStorageException("Failed to delete object: " + e.getMessage());
        }
    }

    @Override
    public void deleteUserData(String directory) {

        deleteObjectsByPrefix(userPhotosBucket, directory);
        deleteObjectsByPrefix(userVideoBucket, directory);
    }

    // ==================== BUCKET ====================

    @Override
    public void createBucket(String bucketName) {

        createBucketIfMissing(bucketName);
    }

    // ==================== EXISTS ====================

    @Override
    public boolean objectExists(String bucket, String objectName) {

        try {
            s3Client.headObject(
                    HeadObjectRequest.builder()
                            .bucket(bucket)
                            .key(objectName)
                            .build());
            return true;
        } catch (NoSuchKeyException e) {
            return false;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) return false;
            log.warn("headObject error: {}", e.getMessage());
            return false;
        }
    }

    // ==================== INTERNAL HELPERS ====================

    private void createBucketIfMissing(String bucketName) {

        try {
            s3Client.headBucket(HeadBucketRequest.builder().bucket(bucketName).build());
        } catch (NoSuchBucketException e) {
            log.info("Bucket {} does not exist, creating...", bucketName);
            try {
                s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
                log.info("Created bucket: {}", bucketName);
            } catch (S3Exception ex) {
                log.error("Failed to create bucket {}: {}", bucketName, ex.getMessage());
                throw new BucketCreateException(ex.getMessage());
            }
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                try {
                    s3Client.createBucket(CreateBucketRequest.builder().bucket(bucketName).build());
                    log.info("Created bucket: {}", bucketName);
                } catch (S3Exception ex) {
                    throw new BucketCreateException(ex.getMessage());
                }
            } else {
                log.warn("headBucket error: {}", e.getMessage());
            }
        }
    }

    private String buildObjectName(String path, String fileName) {

        if (path == null || path.isBlank()) return fileName;
        return path.endsWith("/") ? path + fileName : path + "/" + fileName;
    }

    private void deleteObjectsByPrefix(String bucket, String prefix) {

        if (prefix == null || prefix.isBlank()) return;
        String normalized = prefix.endsWith("/") ? prefix : prefix + "/";

        try {
            ListObjectsV2Request listRequest = ListObjectsV2Request.builder()
                    .bucket(bucket)
                    .prefix(normalized)
                    .build();

            List<ObjectIdentifier> toDelete = new ArrayList<>();
            ListObjectsV2Response listResponse;
            do {
                listResponse = s3Client.listObjectsV2(listRequest);
                for (S3Object obj : listResponse.contents()) {
                    toDelete.add(ObjectIdentifier.builder().key(obj.key()).build());
                }
                listRequest = listRequest.toBuilder()
                        .continuationToken(listResponse.nextContinuationToken())
                        .build();
            } while (listResponse.isTruncated());

            if (toDelete.isEmpty()) {
                log.info("No objects to delete under prefix {}/{}", bucket, normalized);
                return;
            }

            // AWS SDK v2 удаляет до 1000 объектов за раз
            for (int i = 0; i < toDelete.size(); i += 1000) {
                int end = Math.min(i + 1000, toDelete.size());
                List<ObjectIdentifier> batch = toDelete.subList(i, end);
                s3Client.deleteObjects(
                        DeleteObjectsRequest.builder()
                                .bucket(bucket)
                                .delete(Delete.builder().objects(batch).build())
                                .build());
            }
            log.info("Deleted {} objects under prefix {}/{}", toDelete.size(), bucket, normalized);
        } catch (Exception e) {
            log.error("Failed to delete objects under prefix {}/{}: {}", bucket, normalized, e.getMessage(), e);
            throw new MinioStorageException(e.getMessage());
        }
    }

    @Override
    public String generatePresignedPutUrl(String bucket, String objectName, int expirySeconds, String contentType) {

        try {
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucket)
                    .key(objectName)
                    .contentType(contentType)
                    .build();

            PutObjectPresignRequest presignRequest = PutObjectPresignRequest.builder()
                    .signatureDuration(Duration.ofSeconds(expirySeconds))
                    .putObjectRequest(putObjectRequest)
                    .build();

            PresignedPutObjectRequest presigned = s3Presigner.presignPutObject(presignRequest);
            log.info("presigned PUT: {}", presigned.url());
            return presigned.url().toString();
        } catch (Exception e) {
            log.error("Failed to generate presigned PUT URL: {}", e.getMessage(), e);
            throw new UrlGenerateException("Failed to generate presigned PUT URL: " + e.getMessage());
        }
    }

    @Override
    public byte[] downloadAsBytes(String bucket, String objectName) {

        try {
            ResponseBytes<GetObjectResponse> objectBytes = s3Client.getObjectAsBytes(
                    GetObjectRequest.builder()
                            .bucket(bucket)
                            .key(objectName)
                            .build());
            return objectBytes.asByteArray();
        } catch (S3Exception e) {
            log.error("Failed to download from S3: {}/{}: {}", bucket, objectName, e.getMessage(), e);
            throw new MinioStorageException("Failed to download from S3: " + e.getMessage());
        }
    }
}