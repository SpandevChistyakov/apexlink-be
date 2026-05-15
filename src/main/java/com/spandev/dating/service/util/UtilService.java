package com.spandev.dating.service.util;

import com.spandev.dating.dto.user.UserInteractionUrlsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.exception.common.GetBytesException;
import com.spandev.dating.exception.common.GetInputStreamException;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.RedisTemplateRecoveryRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.UserCacheService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UtilService {

    private final UserCacheService cacheService;

    private final RedisTemplateRecoveryRepository recoveryRepository;

    private final UserPhotoRepository photoRepository;

    private final RecoveryStatusCache recoveryStatusCache;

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

    public Map<Long, UserInteractionUrlsDto> getInteractionUrlsBatch(List<User> users) {

        return getUrlsBatchWithFallback(
                users,
                cacheService::getPreviewGalleryUrlsFromCache,
                cacheService::getPreviewUrlsBatch,
                "preview URLs"
        );
    }

    public Map<Long, UserInteractionUrlsDto> getInteractionBlurredUrlsBatch(List<User> users) {

        return getUrlsBatchWithFallback(
                users,
                cacheService::getPreviewGalleryBlurredUrlsFromCache,
                cacheService::getPreviewBlurredUrlsBatch,
                "blurred preview URLs"
        );
    }

    private <T> Map<Long, T> getUrlsBatchWithFallback(
            List<User> users,
            Function<User, T> cacheFetcher,
            Function<List<User>, Map<Long, T>> dbFetcher,
            String operationName) {

        if (recoveryStatusCache.getRecoveryStatus()) {

            log.warn("Recovery mode active. Fetching {} from PG", operationName);
            return dbFetcher.apply(users);
        }

        try {

            Map<Long, T> map = new HashMap<>();
            for (User user : users) {

                map.put(user.getId(), cacheFetcher.apply(user));
            }
            return map;
        } catch (Exception e) {

            log.warn("Redis unavailable for {}. Switching recovery flag to TRUE", operationName);
            recoveryRepository.setRecoveryStatus(true);
            log.warn("Falling back to PG for {}", operationName);
            return dbFetcher.apply(users);
        }
    }

    @Transactional(readOnly = true)
    public Map<Long, Integer> getUserPhotoCntBatch(List<Long> userIds) {

        FinalModerationStatus status = FinalModerationStatus.APPROVED;
        List<Object[]> results = photoRepository.getApprovedPhotoCountByUserBatch(userIds, status);
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> row[1] != null ? ((Number) row[1]).intValue() : 0
                ));
    }

}
