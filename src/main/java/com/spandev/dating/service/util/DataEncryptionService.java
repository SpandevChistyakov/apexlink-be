package com.spandev.dating.service.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;

@Service
public class DataEncryptionService {

    private static final String ALGORITHM = "AES/GCM/NoPadding";

    private static final int IV_LENGTH = 12; // 12 байт для GCM

    private static final int GCM_TAG_LENGTH = 128; // бит

    private final SecretKey aesKey;

    private final byte[] hmacKey;

    // Конструктор с инициализацией ключей
    public DataEncryptionService(
            @Value("${app.encryption.aes-key:dev-key}")
            String aesKeyString,
            @Value("${app.encryption.hmac-key:dev-key}")
            String hmacKeyString) {

        // 1. Инициализируем AES ключ (первые 32 байта строки)
        byte[] aesBytes = aesKeyString.getBytes(StandardCharsets.UTF_8);
        if (aesBytes.length < 32) {
            aesBytes = Arrays.copyOf(aesBytes, 32); // Дополняем если меньше
        }
        this.aesKey = new SecretKeySpec(aesBytes, 0, 32, "AES");

        // 2. Инициализируем HMAC ключ (32 байта)
        byte[] hmacBytes = hmacKeyString.getBytes(StandardCharsets.UTF_8);
        if (hmacBytes.length < 32) {
            hmacBytes = Arrays.copyOf(hmacBytes, 32);
        }
        this.hmacKey = Arrays.copyOfRange(hmacBytes, 0, 32);
    }

    // Генерация IV
    public byte[] generateIv() {

        byte[] iv = new byte[IV_LENGTH];
        new SecureRandom().nextBytes(iv);
        return iv;
    }

    // Шифрование
    public byte[] encrypt(String email, byte[] iv) {

        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.ENCRYPT_MODE, aesKey, spec);
            return cipher.doFinal(email.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    // Расшифровка
    public String decrypt(byte[] encrypted, byte[] iv) {

        try {
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            GCMParameterSpec spec = new GCMParameterSpec(GCM_TAG_LENGTH, iv);
            cipher.init(Cipher.DECRYPT_MODE, aesKey, spec);
            byte[] decrypted = cipher.doFinal(encrypted);
            return new String(decrypted, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new RuntimeException();
        }
    }

    // HMAC для поиска (упрощённая реализация)
//    public String hmac(String email) {
//
//        try {
//            javax.crypto.Mac hmac = javax.crypto.Mac.getInstance("HmacSHA256");
//            SecretKeySpec keySpec = new SecretKeySpec(hmacKey, "HmacSHA256");
//            hmac.init(keySpec);
//
//            String normalized = email.trim().toLowerCase();
//            byte[] hash = hmac.doFinal(normalized.getBytes(StandardCharsets.UTF_8));
//
//            // Конвертируем в HEX
//            StringBuilder hex = new StringBuilder();
//            for (byte b : hash) {
//                hex.append(String.format("%02x", b));
//            }
//            return hex.toString();
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to compute HMAC", e);
//        }
//    }
}