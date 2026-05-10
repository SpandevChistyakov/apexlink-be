package com.spandev.dating.adminService.util;

import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceUtil {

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

    public FinalModerationStatus getFinalStatus(AiModerationVerdict verdict) {

        // CLEAN -> APPROVED
        // REJECTED -> REJECTED
        // SUSPICIOUS -> PENDING
        return switch (verdict) {
            case CLEAN -> FinalModerationStatus.APPROVED;
            case REJECTED -> FinalModerationStatus.REJECTED;
            case SUSPICIOUS -> FinalModerationStatus.PENDING;
        };
    }
}
