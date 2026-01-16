package com.spandev.dating.service.util;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class UserAgentExtractor {

    private static final int MAX_USER_AGENT_LENGTH = 256;

    /**
     * Извлекает и нормализует User-Agent из запроса
     */
    public String extractUserAgent(HttpServletRequest request) {

        if (request == null) {
            return "Unknown";
        }

        // 1. Получаем заголовок
        String rawUserAgent = request.getHeader("User-Agent");

        // 2. Проверяем на null/пустоту
        if (!StringUtils.hasText(rawUserAgent)) {
            return "Unknown";
        }

        // 3. Обрезаем до максимальной длины (для БД)
        String truncated = truncateUserAgent(rawUserAgent);

        // 4. Очищаем от опасных символов (опционально)
        return cleanUserAgent(truncated);

    }

    /**
     * Обрезает User-Agent до максимальной длины
     * Сохраняет начало (там основная информация)
     */
    private String truncateUserAgent(String userAgent) {

        if (userAgent.length() <= MAX_USER_AGENT_LENGTH) {
            return userAgent;
        }

        // Обрезаем, но оставляем основную информацию
        // Обычно в начале: Mozilla/5.0 (Windows NT 10.0; Win64; x64)
        String truncated = userAgent.substring(0, MAX_USER_AGENT_LENGTH);

        // Добавляем эллипсис чтобы показать что обрезано
        return truncated + "...[truncated]";
    }

    /**
     * Очищает User-Agent от потенциально опасных символов
     */
    private String cleanUserAgent(String userAgent) {
        // Убираем управляющие символы, но сохраняем кириллицу и т.д.
        return userAgent.replaceAll("[\\x00-\\x1F\\x7F]", "");
    }

    /**
     * Определяет тип устройства по User-Agent
     */
    public String detectDeviceType(String userAgent) {

        if (userAgent == null || userAgent.equals("Unknown")) {
            return "unknown";
        }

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

    /**
     * Определяет ОС по User-Agent
     */
    public String detectOS(String userAgent) {

        if (userAgent == null || userAgent.equals("Unknown")) {
            return "unknown";
        }

        String ua = userAgent.toLowerCase();

        if (ua.contains("windows")) {
            return "windows";
        } else if (ua.contains("mac os") || ua.contains("macos")) {
            return "macos";
        } else if (ua.contains("linux")) {
            return "linux";
        } else if (ua.contains("android")) {
            return "android";
        } else if (ua.contains("ios") || ua.contains("iphone")) {
            return "ios";
        } else {
            return "other";
        }
    }
}
