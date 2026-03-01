package com.spandev.dating.service.util;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;

@Component
@Slf4j
public class DeviceFingerprintGenerator {

    private final HmacUtil hmacUtil;

    public DeviceFingerprintGenerator(HmacUtil hmacUtil) {

        this.hmacUtil = hmacUtil;
    }

    /**
     * Генерирует уникальный отпечаток устройства
     * Использует несколько параметров для уникальности
     */
    public String generateFingerprint(HttpServletRequest request) {

        if (request == null) {
            return generateRandomFingerprint();
        }

        try {
            // 1. Собираем компоненты для fingerprint
            String fingerprintData = buildFingerprintData(request);

            // 2. Хэшируем для консистентности и приватности
            String fingerprint = hmacUtil.hmacForDeviceFingerprint(fingerprintData);

            log.debug("Generated device fingerprint: {} (from {} chars)",
                    fingerprint.substring(0, 16) + "...",
                    fingerprintData.length());

            return fingerprint;

        } catch (Exception e) {
            log.error("Failed to generate device fingerprint", e);
            return generateRandomFingerprint();
        }
    }

    /**
     * Собирает данные для fingerprint
     */
    private String buildFingerprintData(HttpServletRequest request) {

        StringBuilder data = new StringBuilder();

        // 1. User-Agent (основной компонент)
        String userAgent = request.getHeader("User-Agent");
        if (userAgent != null) {
            data.append(normalizeUserAgent(userAgent));
        }

        // 2. Accept заголовки
        appendHeaderIfPresent(data, request, "Accept");
        appendHeaderIfPresent(data, request, "Accept-Language");
        appendHeaderIfPresent(data, request, "Accept-Encoding");
        appendHeaderIfPresent(data, request, "Accept-Charset");

        // 3. Современные браузерные заголовки
        appendHeaderIfPresent(data, request, "Sec-Ch-Ua");
        appendHeaderIfPresent(data, request, "Sec-Ch-Ua-Mobile");
        appendHeaderIfPresent(data, request, "Sec-Ch-Ua-Platform");

        // 4. IP адрес (только первые 2 октета для IPv4, префикс для IPv6)
        String ip = getIpForFingerprint(request);
        if (ip != null) {
            data.append("|IP:").append(maskIp(ip));
        }

        // 5. Timezone (если пришло с клиента)
        String timezone = request.getHeader("X-Client-Timezone");
        if (timezone != null) {
            data.append("|TZ:").append(timezone);
        }

        // 6. Screen resolution (если пришло с клиента)
        String screen = request.getHeader("X-Client-Screen");
        if (screen != null) {
            data.append("|SCR:").append(screen);
        }

        return data.toString();
    }

    /**
     * Нормализует User-Agent (убирает версии, оставляет основную структуру)
     */
    private String normalizeUserAgent(String userAgent) {

        if (userAgent == null) return "";

        // Упрощаем User-Agent для консистентности
        String simplified = userAgent
                .replaceAll("\\d+(\\.\\d+)+", "[VERSION]") // Версии -> [VERSION]
                .replaceAll("\\s+", " ")                    // Множественные пробелы
                .trim();

        return simplified.substring(0, Math.min(simplified.length(), 200));
    }

    /**
     * Маскирует IP для fingerprint (приватность + консистентность)
     */
    private String maskIp(String ip) {

        if (ip == null) return "";

        try {
            if (ip.contains(".")) {
                // IPv4: 192.168.1.1 -> 192.168.*.*
                String[] parts = ip.split("\\.");
                if (parts.length >= 2) {
                    return parts[0] + "." + parts[1] + ".*.*";
                }
            } else if (ip.contains(":")) {
                // IPv6: сокращаем
                return ip.substring(0, Math.min(ip.length(), 16));
            }
        } catch (Exception e) {
            log.warn("Failed to mask IP: {}", ip, e);
        }

        return "UNKNOWN_IP";
    }

    /**
     * Получает IP для fingerprint (с учётом прокси)
     */
    private String getIpForFingerprint(HttpServletRequest request) {

        IpAddressExtractor ipExtractor = new IpAddressExtractor();
        String ip = ipExtractor.getClientIp(request);

        // Не используем приватные IP в fingerprint
        if (ipExtractor.isPrivateIp(ip)) {
            return "PRIVATE_IP";
        }

        return ip;
    }

    private void appendHeaderIfPresent(StringBuilder builder,
                                       HttpServletRequest request,
                                       String headerName) {

        String value = request.getHeader(headerName);
        if (value != null && !value.trim().isEmpty()) {
            builder.append("|").append(headerName).append(":")
                    .append(value.trim());
        }
    }

    /**
     * Fallback: случайный fingerprint если не удалось сгенерировать
     */
    private String generateRandomFingerprint() {

        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[16];
        random.nextBytes(bytes);
        return "RND_" + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(bytes);
    }

    /**
     * Определяет тип устройства по fingerprint компонентам
     */
    public String detectDeviceTypeFromRequest(HttpServletRequest request) {

        String userAgent = request.getHeader("User-Agent");
        if (userAgent == null) return "unknown";

        String ua = userAgent.toLowerCase();

        if (ua.contains("mobile") || ua.contains("android") ||
                ua.contains("iphone") || ua.contains("ipad")) {
            return "mobile";
        } else if (ua.contains("tablet")) {
            return "tablet";
        } else {
            return "desktop";
        }
    }
}
