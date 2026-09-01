package com.spandev.dating.scheduler;

import com.spandev.dating.repository.ChangePasswordRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class ExpiredPasswordChangeRequestCleaner {

    private final ChangePasswordRequestRepository repository;

    @Scheduled(cron = "${app.password-change-request-cleaner-cron}")
    @Transactional
    public void cleanExpiredPasswordChangeRequests() {

        log.info("Удаляю просроченные запросы на изменение пароля");
        Instant _15minutesAgo = Instant.now().minus(15, ChronoUnit.MINUTES);
        int deletedCount = repository.clearExpiredRequests(_15minutesAgo);
        log.info("Удалено записей: {}", deletedCount);
    }

}
