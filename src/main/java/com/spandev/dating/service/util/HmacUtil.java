package com.spandev.dating.service.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Slf4j
@Component
public class HmacUtil {

    private static final String ALGORITHM = "HmacSHA256";

    private final SecretKeySpec keySpec;

    public HmacUtil(@Value("${app.encryption.hmac.refresh-token-key}") String base64Key) {

        try {
            byte[] key = Base64.getDecoder().decode(base64Key);

            // Валидация ключа
            if (key.length < 32) {
                log.warn("HMAC key is only {} bytes. Recommended: 32+ bytes", key.length);
            }

            this.keySpec = new SecretKeySpec(key, ALGORITHM);
            log.info("HMAC-SHA256 initialized with {} bit key", key.length * 8);

        } catch (IllegalArgumentException e) {
            log.error("Invalid base64 HMAC key", e);
            throw new RuntimeException("Invalid HMAC key configuration", e);
        } catch (Exception e) {
            log.error("Failed to initialize HMAC", e);
            throw new RuntimeException("Failed to initialize HMAC", e);
        }
    }

    public String hmac(String data) {

        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(keySpec);

            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);

        } catch (Exception e) {
            log.error("HMAC computation failed for data length: {}", data.length(), e);
            throw new RuntimeException("HMAC computation failed", e);
        }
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
