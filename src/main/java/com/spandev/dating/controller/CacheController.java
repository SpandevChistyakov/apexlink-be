package com.spandev.dating.controller;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.VideoAnswerDto;
import com.spandev.dating.helper.cache.iface.CacheService;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.iface.AsyncPhotoService;
import com.spandev.dating.service.iface.UserCacheService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/cache")
public class CacheController {

    private final CacheService cacheService;

    private final UserCacheService userCacheService;

    private final AsyncPhotoService asyncPhotoService;

//    @GetMapping("/createFullViewUrls/{userUuid}")
//    public void createUserFullViewUrls(@PathVariable UUID userUuid) {
//
//        asyncPhotoService.generateAndCachePhotoUrls(userUuid);
//    }

    @GetMapping("/createVideoUrls/{userUuid}")
    public ResponseEntity<ServerResponse<List<VideoAnswerDto>>> createVideoUrls(@PathVariable UUID userUuid) {

        ServerResponse<List<VideoAnswerDto>> response = new ServerResponse<>();
        List<VideoAnswerDto> res = userCacheService.generateUserVideoUrls(userUuid);
        response.setStatus(Status.SUCCESS).setPayload(res);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/fullViewUrl/{userUuid}")
    public ResponseEntity<ServerResponse<UserPhotoUrl>> getUserFullViewUrls(@PathVariable UUID userUuid) {

        return userCacheService.generateUserFullViewPhotoUrls(userUuid);
    }

    @DeleteMapping("/url/{userUuid}")
    @Operation(description = "Удалить все данные из кэша URL ссылок пользователя по userUuid")
    public void deleteFullPhotoUrls(@PathVariable UUID userUuid) {

        userCacheService.evictAllPhotoUrlsCacheByUserUuid(userUuid);
    }

    @GetMapping("/stats/{cacheName}")
    public Map<String, Object> getCacheStats(@PathVariable String cacheName) {

        return cacheService.getCacheStats(cacheName);
    }

    @PostMapping("/clear/{cacheName}")
    public String clearCache(@PathVariable String cacheName) {

        cacheService.clearCache(cacheName);
        return "Cache " + cacheName + " cleared";
    }

    @GetMapping("/all-stats")
    public Map<String, Object> getAllCacheStats() {

        Map<String, Object> allStats = new HashMap<>();
        allStats.put("cities", cacheService.getCacheStats("cities"));
        allStats.put("profiles", cacheService.getCacheStats("profiles"));
        allStats.put("videos", cacheService.getCacheStats("videos"));

        return allStats;
    }
}
