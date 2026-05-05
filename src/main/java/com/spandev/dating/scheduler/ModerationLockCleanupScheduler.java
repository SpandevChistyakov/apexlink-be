package com.spandev.dating.scheduler;

import com.spandev.dating.events.PendingTextsCountChangedEvent;
import com.spandev.dating.repository.ModerationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class ModerationLockCleanupScheduler {

    private final ModerationRepository moderationRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Scheduled(fixedDelay = 30_000)
    public void cleanExpiredModerationLocks() {

        log.debug("Запущена очистка просроченных блокировок в таблице moderation");
        Instant delPoint = Instant.now().minus(10, ChronoUnit.MINUTES);
        int updated = moderationRepository.unlockExpired(delPoint);

        if (updated > 0) {

            log.info("Разблокировано {} записей. Обновляем счётчики", updated);
            eventPublisher.publishEvent(new PendingTextsCountChangedEvent());
        }
    }
}
