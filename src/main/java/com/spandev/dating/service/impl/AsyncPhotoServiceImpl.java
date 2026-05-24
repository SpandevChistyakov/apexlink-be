package com.spandev.dating.service.impl;

import com.spandev.dating.service.iface.AsyncPhotoService;
import com.spandev.dating.service.iface.UserCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class AsyncPhotoServiceImpl implements AsyncPhotoService {

    private final UserCacheService userCacheService;

    @Async
    @Override
    public void generateAndCacheVideoUrls(UUID userUuid) {

        CompletableFuture.runAsync(() -> {

            try {

                userCacheService.getUserVideoUrlsFromCache(userUuid);
                log.info("Асинхронно сгенерированы URL для видео пользователя {}", userUuid);
            } catch (Exception e) {

                log.error("Ошибка при асинхронной генерации видео URL для {}", userUuid, e);
            }
        });
    }
}
