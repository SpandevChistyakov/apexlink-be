package com.spandev.dating.scheduler;

import com.spandev.dating.events.PendingDescriptionCountChangedEvent;
import com.spandev.dating.events.PendingPhotosCountChangedEvent;
import com.spandev.dating.events.PendingTextsCountChangedEvent;
import com.spandev.dating.events.PendingVideosCountChangedEvent;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.repository.PhotoDescriptionModerationRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.VideoAnswerRepository;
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

    private final ModerationRepository textModerationRepository;

    private final PhotoDescriptionModerationRepository descriptionModerationRepository;

    private final UserPhotoRepository userPhotoRepository;

    private final VideoAnswerRepository videoRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Scheduled(fixedDelay = 30_000)
    public void cleanExpiredModerationLocks() {

        log.debug("Запущена очистка просроченных блокировок в таблицах moderation и photoDescriptionModeration");
        Instant delPoint = Instant.now().minus(10, ChronoUnit.MINUTES);

        int textsAffected = textModerationRepository.unlockExpired(delPoint);
        int descriptionsAffected = descriptionModerationRepository.unlockExpired(delPoint);
        int photosAffected = userPhotoRepository.unlockExpired(delPoint);
        int videosAffected = videoRepository.unlockExpired(delPoint);

        if (textsAffected > 0) {

            log.info("Разблокировано {} записей в таблице moderation. Обновляем счётчики", textsAffected);
            eventPublisher.publishEvent(new PendingTextsCountChangedEvent());
        }

        if (descriptionsAffected > 0) {

            log.info("Разблокировано {} записей в таблице photoDescriptionModeration. Обновляем счётчики", descriptionsAffected);
            eventPublisher.publishEvent(new PendingDescriptionCountChangedEvent());
        }

        if (photosAffected > 0) {

            log.info("Разблокировано {} записей в таблице userPhotos. Обновляем счётчики", descriptionsAffected);
            eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());
        }

        if (videosAffected > 0) {

            log.info("Разблокировано {} записей в таблице videoAnswer. Обновляем счётчики", descriptionsAffected);
            eventPublisher.publishEvent(new PendingVideosCountChangedEvent());
        }
    }
}
