package com.spandev.dating.scheduler;

import com.spandev.dating.repository.UserSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class SessionsCleaner {

    private final UserSessionRepository sessionRepository;

    @Scheduled(cron = "${app.session-cleaner-cron}")
    @Transactional
    public void cleanSessions() {

        log.info("Удаляю просроченные сессии");
        int deletedCount = sessionRepository.deleteExpiredSessions(Instant.now());

        if (deletedCount > 0) {
            log.info("Удалено {} просроченных сессий", deletedCount);
        } else {
            log.info("Просроченных сессий не найдено");
        }
    }
}
