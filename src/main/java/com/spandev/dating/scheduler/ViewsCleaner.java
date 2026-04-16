package com.spandev.dating.scheduler;

import com.spandev.dating.repository.ProfileViewRepository;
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
public class ViewsCleaner {

    private final ProfileViewRepository viewRepository;

    @Scheduled(cron = "${app.views-cleaner-cron}")
    @Transactional
    public void cleanViews() {

        log.info("Удаляю просмотры старше 30 дней");
        Instant delPoint = Instant.now().minus(30, ChronoUnit.DAYS);
        int deletedCount = viewRepository.deleteOldViews(delPoint);
        log.info("Удалено просмотров: {}", deletedCount);
    }

}
