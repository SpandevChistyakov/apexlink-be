package com.spandev.dating.service.util;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class HmacUtil {

    private static final String ALGORITHM = "HmacSHA256";

    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();

    private final Map<Purpose, SecretKeySpec> keySpecs = new ConcurrentHashMap<>();

    public enum Purpose {
        REFRESH_TOKEN("refresh-token", false),
        DEVICE_FINGERPRINT("device-fingerprint", false),
        PHOTO_FINGERPRINT("photo-fingerprint", false),
        VIDEO_FINGERPRINT("video-fingerprint", false),
        EMAIL("email", true);

        @Getter
        private final String description;

        @Getter
        private final boolean strictValidation;

        Purpose(String description, boolean strictValidation) {

            this.description = description;
            this.strictValidation = strictValidation;
        }
    }

    public HmacUtil(
            @Value("${app.encryption.hmac.refresh-token-key}") String refreshTokenKey,
            @Value("${app.encryption.hmac.device-fingerprint-key}") String deviceFingerPrintKey,
            @Value("${app.encryption.hmac.photo-fingerprint-key}") String photoFingerPrintKey,
            @Value("${app.encryption.hmac.video-fingerprint-key}") String videoFingerPrintKey,
            @Value("${app.encryption.hmac.email-key}") String emailKey) {

        initializeKey(Purpose.REFRESH_TOKEN, refreshTokenKey);
        initializeKey(Purpose.DEVICE_FINGERPRINT, deviceFingerPrintKey);
        initializeKey(Purpose.PHOTO_FINGERPRINT, photoFingerPrintKey);
        initializeKey(Purpose.VIDEO_FINGERPRINT, videoFingerPrintKey);
        initializeKey(Purpose.EMAIL, emailKey);
    }

    private void initializeKey(Purpose purpose, String base64Key) {

        try {
            byte[] key = Base64.getDecoder().decode(base64Key);

            if (purpose.isStrictValidation() && key.length < 32) {
                log.error("{} HMAC key is only {} bytes. MUST be 32+ bytes for GDPR!",
                        purpose.getDescription(), key.length);
                throw new IllegalArgumentException(
                        purpose.getDescription() + " HMAC key too short. Need 32+ bytes");
            } else if (key.length < 32) {
                log.warn("{} HMAC key is only {} bytes. Recommended: 32+ bytes",
                        purpose.getDescription(), key.length);
            }

            keySpecs.put(purpose, new SecretKeySpec(key, ALGORITHM));
            log.info("{} HMAC-SHA256 initialized with {} bit key",
                    purpose.getDescription(), key.length * 8);

        } catch (IllegalArgumentException e) {
            log.error("Invalid base64 HMAC key for {}: {}", purpose.getDescription(), e.getMessage());
            throw new RuntimeException("Invalid HMAC key configuration for " + purpose.getDescription(), e);
        }
    }

    private String hmac(Purpose purpose, String data) {

        SecretKeySpec keySpec = keySpecs.get(purpose);
        if (keySpec == null) {
            throw new IllegalStateException("HMAC not initialized for purpose: " + purpose);
        }

        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(keySpec);

            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);

        } catch (Exception e) {
            log.error("{} HMAC computation failed for data length: {}",
                    purpose.getDescription(), data.length(), e);
            throw new RuntimeException("HMAC computation failed for " + purpose.getDescription(), e);
        }
    }

    public String hmacForRefreshToken(String data) {

        return hmac(Purpose.REFRESH_TOKEN, data);
    }

    public String hmacForDeviceFingerprint(String data) {

        return hmac(Purpose.DEVICE_FINGERPRINT, data);
    }

    public String hmacForPhotoFingerprint(String data) {

        return hmac(Purpose.PHOTO_FINGERPRINT, data);
    }

    public String hmacForVideoFingerprint(String data) {

        return hmac(Purpose.VIDEO_FINGERPRINT, data);
    }

    public String hmacForEmail(String data) {

        return hmac(Purpose.EMAIL, data);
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
}