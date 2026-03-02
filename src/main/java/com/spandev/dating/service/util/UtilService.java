package com.spandev.dating.service.util;

import com.spandev.dating.exception.common.GetBytesException;
import com.spandev.dating.exception.common.GetInputStreamException;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
@Slf4j
public class UtilService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private static final Pattern ALLOWED_CHARACTERS_PATTERN =
            Pattern.compile("[^\\p{L}\\p{N}\\p{P}\\p{S}\\x20-\\x7E]",
                    Pattern.UNICODE_CHARACTER_CLASS);

    public static final int MAX_FIELD_LENGTH = 1000;

    public String sanitizeProfileFieldText(String text) {

        if (text == null) {

            return "";
        }

        text = text.trim();

        if (!text.isEmpty()) {

            text = ALLOWED_CHARACTERS_PATTERN.matcher(text).replaceAll("");
        }

        if (text.length() > MAX_FIELD_LENGTH) {

            text = text.substring(0, 1000);
        }

        return text;
    }

    public String generateConfirmCode(int length) {

        SecureRandom random = new SecureRandom();
        StringBuilder code = new StringBuilder();

        for (int i = 0; i < length; i++) {
            code.append(random.nextInt(10));
        }

        return code.toString();
    }

    public String getClientIp(HttpServletRequest request) {

        String ip = request.getHeader("X-Forwarded-For");

        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }

        // Если несколько IP через запятую (цепочка прокси), берем первый
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }

        return ip;
    }

    public String getUserAgent(HttpServletRequest request) {

        if (request == null) {
            return "Unknown";
        }

        String userAgent = request.getHeader("User-Agent");

        if (userAgent == null || userAgent.trim().isEmpty()) {
            return "Unknown";
        }

        if (userAgent.length() > 128) {
            userAgent = userAgent.substring(0, 128);
        }

        return userAgent.trim();
    }

    public byte[] getBytes(MultipartFile multipartFile) {

        byte[] bytes;
        try {
            bytes = multipartFile.getBytes();
        } catch (IOException e) {
            throw new GetBytesException(e.getMessage());
        }
        return bytes;
    }

    public InputStream getInputStream(MultipartFile multipartFile) {

        InputStream is;
        try {
            is = multipartFile.getInputStream();
        } catch (IOException e) {
            throw new GetInputStreamException(e.getMessage());
        }
        return is;
    }

}
