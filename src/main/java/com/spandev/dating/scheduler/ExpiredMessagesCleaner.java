package com.spandev.dating.scheduler;

import com.spandev.dating.repository.MessageRepository;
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
public class ExpiredMessagesCleaner {

    private final MessageRepository repository;

    @Scheduled(cron = "${app.messages-cleaner-cron}")
    @Transactional
    public void cleanExpiredMessages() {

        log.info("Удаляю записи из таблицы messages, помеченные как удалённые 30 и более дней назад");
        Instant _30daysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        int deletedCount = repository.clearExpiredMessages(_30daysAgo);
        log.info("Удалено записей: {}", deletedCount);
    }

}
