package com.spandev.dating.configuration;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import java.net.URI;

@Configuration
@Slf4j
public class S3Config {

    @Value("${app.minio.endpoint}")
    private String endpoint;

    @Value("${app.minio.access.key}")
    private String accessKey;

    @Value("${app.minio.secret.key}")
    private String secretKey;

    @Value("${app.minio.region:ru-6}")
    private String region;

    /**
     * Клиент для backend-операций: upload, delete, list, head.
     * Работает через Path-Style — стабильнее с Selectel при бэкенд-вызовах.
     */
    @Bean
    public S3Client s3Client() {

        return S3Client.builder()
                .region(Region.of(region))
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .forcePathStyle(true)
                .build();
    }

    /**
     * Presigner ТОЛЬКО для генерации presigned URL (GET и PUT).
     * НЕ ставим forcePathStyle(true) — иначе будет Path-Style и CORS сломается.
     * При добавлении checksum-related настроек — проверяем совместимость с Selectel.
     */
    @Bean
    public S3Presigner s3Presigner() {

        return S3Presigner.builder()
                .region(Region.of(region))
                .endpointOverride(URI.create(endpoint))
                .credentialsProvider(StaticCredentialsProvider.create(
                        AwsBasicCredentials.create(accessKey, secretKey)))
                .build();
    }
}