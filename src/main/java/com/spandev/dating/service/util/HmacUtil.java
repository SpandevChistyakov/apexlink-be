package com.spandev.dating.service.util;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class HmacUtil {

    private static final String ALGORITHM = "HmacSHA256";

    private static final char[] HEX_ARRAY = "0123456789abcdef".toCharArray();

    private static final int BUFFER_SIZE = 8192; // 8KB буфер для чтения файлов

    private final Map<Purpose, SecretKeySpec> keySpecs = new ConcurrentHashMap<>();

    public enum Purpose {
        REFRESH_TOKEN("refresh-token", false),
        DEVICE_FINGERPRINT("device-fingerprint", false),
        PHOTO_FINGERPRINT("photo-fingerprint", false),
        VIDEO_FINGERPRINT("video-fingerprint", false),
        EMAIL("email", false),
        PHONE("phone", false),
        DEFAULT("default", false);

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
            @Value("${app.encryption.hmac.email-key}") String emailKey,
            @Value("${app.encryption.hmac.phone-key}") String phone,
            @Value("${app.encryption.hmac.default-key}") String defaultKey) {

        initializeKey(Purpose.REFRESH_TOKEN, refreshTokenKey);
        initializeKey(Purpose.DEVICE_FINGERPRINT, deviceFingerPrintKey);
        initializeKey(Purpose.PHOTO_FINGERPRINT, photoFingerPrintKey);
        initializeKey(Purpose.VIDEO_FINGERPRINT, videoFingerPrintKey);
        initializeKey(Purpose.EMAIL, emailKey);
        initializeKey(Purpose.PHONE, phone);
        initializeKey(Purpose.DEFAULT, defaultKey);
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

    // Оригинальный метод для строк (не меняем)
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

    // Метод для byte[] (для фото и видео)
    private String hmac(Purpose purpose, byte[] data) {

        SecretKeySpec keySpec = keySpecs.get(purpose);
        if (keySpec == null) {
            throw new IllegalStateException("HMAC not initialized for purpose: " + purpose);
        }

        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(keySpec);
            byte[] hash = mac.doFinal(data);
            return bytesToHex(hash);
        } catch (Exception e) {
            log.error("{} HMAC computation failed for data size: {} bytes",
                    purpose.getDescription(), data.length, e);
            throw new RuntimeException("HMAC computation failed for " + purpose.getDescription(), e);
        }
    }

    // Метод для InputStream
    private String hmac(Purpose purpose, InputStream inputStream) throws IOException {

        SecretKeySpec keySpec = keySpecs.get(purpose);
        if (keySpec == null) {
            throw new IllegalStateException("HMAC not initialized for purpose: " + purpose);
        }

        try {
            Mac mac = Mac.getInstance(ALGORITHM);
            mac.init(keySpec);

            byte[] buffer = new byte[BUFFER_SIZE];
            int bytesRead;
            long totalBytes = 0;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                mac.update(buffer, 0, bytesRead);
                totalBytes += bytesRead;
            }

            byte[] hash = mac.doFinal();
            log.debug("{} HMAC computed for {} bytes", purpose.getDescription(), totalBytes);

            return bytesToHex(hash);

        } catch (Exception e) {
            log.error("{} HMAC computation failed for input stream", purpose.getDescription(), e);
            throw new RuntimeException("HMAC computation failed for " + purpose.getDescription(), e);
        }
    }

    // Метод для File
    private String hmac(Purpose purpose, File file) throws IOException {

        if (!file.exists()) {
            throw new IllegalArgumentException("File does not exist: " + file.getAbsolutePath());
        }
        if (!file.canRead()) {
            throw new IllegalArgumentException("Cannot read file: " + file.getAbsolutePath());
        }

        log.debug("Computing {} HMAC for file: {} (size: {} bytes)",
                purpose.getDescription(), file.getName(), file.length());

        try (InputStream is = new BufferedInputStream(new FileInputStream(file))) {
            return hmac(purpose, is);
        }
    }

    public String hmacForRefreshToken(String data) {

        return hmac(Purpose.REFRESH_TOKEN, data);
    }

    public String hmacForDeviceFingerprint(String data) {

        return hmac(Purpose.DEVICE_FINGERPRINT, data);
    }

    public String hmacForEmail(String data) {

        if (data == null || data.isBlank()) {
            throw new IllegalArgumentException("Email cannot be null or blank");
        }

        String normalized = data.trim().toLowerCase();
        return hmac(Purpose.EMAIL, normalized);
    }

    public String hmacForPhone(String data) {

        return hmac(Purpose.PHONE, data);
    }

    public String hmacForDefault(String data) {

        return hmac(Purpose.DEFAULT, data);
    }

    public String hmacForPhotoHash(byte[] photoBytes) {

        return hmac(Purpose.PHOTO_FINGERPRINT, photoBytes);
    }

    public String hmacForPhotoHash(InputStream photoStream) {

        String res = null;

        try {
            res = hmac(Purpose.PHOTO_FINGERPRINT, photoStream);
        } catch (IOException e) {
            // ignore
        }

        return res;
    }

    // HMAC для видео из MultipartFile (оставлено для других мест)
    public String hmacForVideoHash(MultipartFile file) throws IOException {

        try (InputStream is = file.getInputStream()) {
            return hmac(Purpose.VIDEO_FINGERPRINT, is);
        }
    }

    // HMAC для видео из File (используется в VideoFileServiceImpl)
    public String hmacForVideoHash(File file) throws IOException {

        return hmac(Purpose.VIDEO_FINGERPRINT, file);
    }

    // Вспомогательный метод для конвертации byte[] в hex
    private String bytesToHex(byte[] bytes) {

        char[] hexChars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int v = bytes[i] & 0xFF;
            hexChars[i * 2] = HEX_ARRAY[v >>> 4];
            hexChars[i * 2 + 1] = HEX_ARRAY[v & 0x0F];
        }
        return new String(hexChars);
    }

    public String sha256(String content) {

        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(content.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}