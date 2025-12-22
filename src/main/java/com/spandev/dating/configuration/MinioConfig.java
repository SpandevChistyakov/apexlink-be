package com.spandev.dating.configuration;

import io.minio.MinioClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@Slf4j
public class MinioConfig {

    @Value("${app.minio.endpoint}")
    private String minioEndpoint;

    @Value("${app.minio.access.key}")
    private String minioAccessKey;

    @Value("${app.minio.secret.key}")
    private String minioSecretKey;

    @Bean
    public MinioClient configMinio() {

        try {

            MinioClient minioClient = MinioClient.builder()
                    .endpoint(minioEndpoint)
                    .credentials(minioAccessKey, minioSecretKey)
                    .build();

            minioClient.ignoreCertCheck();

            log.info("MinIOClient успешно настроен для хоста {}", minioEndpoint);

            return minioClient;
        } catch (Exception e) {

            log.error("Не могу настроить конфигурацию MinIO: {}", e.getMessage());
            throw new RuntimeException("Не могу настроить конфигурацию MinIO", e);
        }
    }
}
