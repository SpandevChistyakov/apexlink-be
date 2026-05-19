package com.spandev.dating.controller;

import com.spandev.dating.annotation.RequireSuperAdmin;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserVideoService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.Status;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cache")
public class CacheController {

    private final UserCacheService userCacheService;

    private final UserVideoService userVideoService;

    private final RedisTemplate<String, String> redisTemplate;

    private final CacheUtil cacheUtil;

    @GetMapping("/videoUrls/{userUuid}")
    public ResponseEntity<ServerResponse<List<VideoAnswerDto>>> createVideoUrls(
            @AuthenticationPrincipal User currentUser,
            @PathVariable UUID userUuid) {

        ServerResponse<List<VideoAnswerDto>> response = new ServerResponse<>();

        boolean notVerified = !currentUser.getVerified();
        boolean notMyProfile = !currentUser.getUuidId().equals(userUuid);

        if (notVerified && notMyProfile) {

            response.setStatus(Status.NOT_VERIFIED).setPayload(null);
        } else {

            List<VideoAnswerDto> res = userVideoService.getUserVideo(currentUser, userUuid);
            response.setStatus(Status.SUCCESS).setPayload(res);
        }

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @DeleteMapping("/url/{userUuid}")
    @Operation(description = "Удалить все данные из кэша URL ссылок пользователя по userUuid")
    public void deleteFullPhotoUrls(@PathVariable UUID userUuid) {

        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
    }

    @DeleteMapping("/videos/{userUuid}")
    @Operation(description = "Удалить все данные из кэша видео URL ссылок пользователя по userUuid")
    public void deleteVideoUrls(@PathVariable UUID userUuid) {

        userCacheService.evictVideoCache(userUuid);
    }

    @RequireSuperAdmin
    @DeleteMapping
    @Operation(description = "Удалить данные из Redis")
    public ResponseEntity<Void> deleteLikeStatsCache(@AuthenticationPrincipal User currentUser) {

        assert redisTemplate.getConnectionFactory() != null;
        redisTemplate.getConnectionFactory().getConnection().flushDb();

        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/cities")
    @Operation(description = "Удалить данные городов из кэша")
    public ResponseEntity<Void> deleteAllCitiesCache() {

        cacheUtil.evictAllCitySearchCache();
        cacheUtil.evictAllCityValidationCache();

        return ResponseEntity.noContent().build();
    }

}
