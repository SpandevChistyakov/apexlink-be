package com.spandev.dating.service.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Component
@Slf4j
public class EmailHmacUtil {

    private static final String ALGORITHM = "HmacSHA256";
    private final SecretKeySpec keySpec;

    public EmailHmacUtil(@Value("${app.encryption.hmac.email-key}") String base64Key) {
        try {
            // ✅ ПРАВИЛЬНО: decode принимает String, а не byte[]
            byte[] key = Base64.getDecoder().decode(base64Key);

            // Более строгая валидация для email
            if (key.length < 32) {
                log.error("Email HMAC key is only {} bytes. MUST be 32+ bytes for GDPR!",
                        key.length);
                throw new IllegalArgumentException(
                        "Email HMAC key too short. Need 32+ bytes for data protection"
                );
            }

            this.keySpec = new SecretKeySpec(key, ALGORITHM);
            log.info("Email HMAC-SHA256 initialized with {} bit key", key.length * 8);

        } catch (IllegalArgumentException e) {
            log.error("Invalid base64 email HMAC key: {}", e.getMessage());
            throw new RuntimeException("Invalid email HMAC key configuration. Check app.encryption.hmac.email-key", e);
        } catch (Exception e) {
            log.error("Failed to initialize email HMAC", e);
            throw new RuntimeException("Email HMAC initialization failed", e);
        }
    }

    public String hmac(String data) {
        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(keySpec);

            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);

        } catch (Exception e) {
            log.error("Email HMAC computation failed", e);
            throw new RuntimeException("Email HMAC failed", e);
        }
    }

    /**
     * Специальный метод для email с нормализацией
     */
    public String hmacEmail(String email) {
        String normalized = normalizeEmail(email);
        return hmac(normalized);
    }

    public String normalizeEmail(String email) {
        if (email == null) {
            throw new IllegalArgumentException("Email cannot be null");
        }

        String trimmed = email.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException("Email cannot be empty");
        }

        return trimmed.toLowerCase();
    }

    private String bytesToHex(byte[] bytes) {
        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_ARRAY[v >>> 4];
            hexChars[i * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars);
    }

    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();
}
