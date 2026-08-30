package com.spandev.dating.scheduler;

import com.spandev.dating.repository.MuteIntervalRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@Slf4j
@RequiredArgsConstructor
public class MuteChatCleaner {

    private final MuteIntervalRepository repository;

    @Scheduled(cron = "${app.mute-chat-cleaner-cron}")
    @Transactional
    public void cleanMuteChats() {

        log.info("Удаляю просроченные записи из таблицы mute_intervals");
        int deletedCount = repository.deleteByMuteUntilBefore(Instant.now());
        log.info("Удалено записей: {}", deletedCount);
    }

}
