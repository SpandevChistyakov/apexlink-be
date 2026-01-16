package com.spandev.dating.service.util;

import com.maxmind.geoip2.DatabaseReader;
import com.maxmind.geoip2.model.CityResponse;
import lombok.Builder;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@Component
@Slf4j
public class GeoIpService {

    private final DatabaseReader databaseReader;



    public GeoIpService(
            @Value("${app.maxmind-db}") String databasePath,
            @Value("${app.geoip.init-db-if-missing:true}") boolean initDbIfMissing) {

        DatabaseReader reader = null; // Локальная переменная для безопасности
        File databaseFile = new File(databasePath);
        boolean dbFileExists = databaseFile.exists();

        try {
            if (!dbFileExists && initDbIfMissing) {
                log.warn("GeoIP database not found at {}. Attempting to create from resources...", databasePath);
                databaseFile = extractDatabaseFromResources(databasePath);
                dbFileExists = (databaseFile != null);
            }

            if (dbFileExists) {
                reader = new DatabaseReader.Builder(databaseFile).build();
                log.info("GeoIP database loaded successfully from: {}", databaseFile.getAbsolutePath());
            } else {
                log.warn("GeoIP database not found at {}. Geo lookup will return 'unknown'.", databasePath);
                // Оставляем reader = null
            }

        } catch (Exception e) {
            log.error("Failed to load GeoIP database from: {}", databasePath, e);
            // В случае ошибки reader остаётся null, что безопасно
        }

        // Присваиваем финальное значение полю класса
        this.databaseReader = reader;
    }

    /**
     * Извлекает базу данных из ресурсов JAR-файла на диск.
     * Полезно для разработки и тестов.
     */
    private File extractDatabaseFromResources(String targetPath) {

        String resourcePath = "geo/GeoLite2-City.mmdb"; // Путь к файлу в src/main/resources
        File targetFile = new File(targetPath);

        try (InputStream inputStream = new ClassPathResource(resourcePath).getInputStream()) {
            // Создаём необходимые директории
            targetFile.getParentFile().mkdirs();
            // Копируем файл
            Files.copy(inputStream, targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            log.info("Created GeoIP database from resources at: {}", targetPath);
            return targetFile;
        } catch (IOException | IllegalArgumentException e) {
            log.error("Could not extract GeoIP database from resources. Ensure the file '{}' exists in your resources.", resourcePath, e);
            return null;
        }
    }

    public GeoData lookup(String ip) {
        // Если databaseReader не был инициализирован, сразу возвращаем unknown
        if (databaseReader == null || ip == null || ip.trim().isEmpty()) {
            return GeoData.unknown();
        }

        try {
            InetAddress ipAddress = InetAddress.getByName(ip);
            CityResponse response = databaseReader.city(ipAddress);

            // Проверяем, что ответ не null и содержит нужные данные
            String countryCode = (response.getCountry() != null && response.getCountry().getIsoCode() != null)
                    ? response.getCountry().getIsoCode()
                    : "UN";

            String countryName = (response.getCountry() != null && response.getCountry().getName() != null)
                    ? response.getCountry().getName()
                    : "Unknown";

            String cityName = (response.getCity() != null && response.getCity().getName() != null)
                    ? response.getCity().getName()
                    : "Unknown";

            return GeoData.builder()
                    .countryCode(countryCode)
                    .countryName(countryName)
                    .city(cityName)
                    .latitude(response.getLocation() != null ? response.getLocation().getLatitude() : null)
                    .longitude(response.getLocation() != null ? response.getLocation().getLongitude() : null)
                    .build();

        } catch (Exception e) {
            log.debug("GeoIP lookup failed for IP: {}. Error: {}", ip, e.getMessage());
            return GeoData.unknown();
        }
    }

    // Вложенный DTO класс для результата
    @Data
    @Builder
    public static class GeoData {

        private String countryCode;

        private String countryName;

        private String city;

        private Double latitude;

        private Double longitude;

        public static GeoData unknown() {

            return GeoData.builder()
                    .countryCode("UN")
                    .countryName("Unknown")
                    .city("Unknown")
                    .build();
        }
    }
}