package com.spandev.dating.scheduler;

import com.spandev.dating.entity.User;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.VideoAnswerRepository;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.HmacUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserCleaner {

    private final UserRepository userRepository;

    private final UserPhotoRepository userPhotoRepository;

    private final VideoAnswerRepository videoAnswerRepository;

    private final HmacUtil hmacUtil;

    private final MinioService minioService;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher applicationEventPublisher;

    @Value("${app.user.days-before-deactivate}")
    private int daysBeforeDeactivate;

    /**
     * Метод анонимизирует пользователей, которые были переведены в статус softDeleted
     * 30 дней назад. Так же удаляются фото и видео из MinIO и данные из ES
     */
    @Transactional
    @Scheduled(cron = "${app.user-cleaner-cron}")
    public void cleanUsers() {

        log.info("Анонимизирую пользователей, переведённых в статус softDeleted 30 дней назад");
        int hours = (29 * 24) + 12; // 29.5 суток
        Instant delPoint = Instant.now().minus(hours, ChronoUnit.HOURS);

        List<User> usersToDel = userRepository.findAllToAnonymize(delPoint, DeletionReason.NO_ACTIVITY);

        List<String> minioDirs = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();

        for (User user : usersToDel) {

            minioDirs.add(hmacUtil.sha256(user.getUuidId().toString()));
            userIds.add(user.getId());

            setAnonymizedUser(user);
            userCacheService.evictProfileCache(user.getUuidId());
        }

        userPhotoRepository.deleteAllByUserIn(userIds);
        videoAnswerRepository.deleteAllByUserIn(userIds);

        for (int i = 0; i < minioDirs.size(); i++) {

            // Delete data from ES and MinIO
            applicationEventPublisher.publishEvent(new UserEvents.UserDeletedEvent(userIds.get(i)));
            minioService.deleteUserData(minioDirs.get(i));
        }
    }

    /**
     * Метод деактивирует (DeletionReason.NO_ACTIVITY) пользователей,
     * которые были неактивны daysBeforeDeactivate дней и более
     */
    @Transactional
    @Scheduled(cron = "${app.user.no-active-deactivate}")
    public void deactivateNoActive() {

        log.debug("Starting deactivation of inactive users");

        long timePoint = Instant.now().minus(daysBeforeDeactivate, ChronoUnit.DAYS).toEpochMilli() / 1000;

        List<User> usersToDeactivate = userRepository.findAllNotActive(timePoint, AccessType.APP_USER);

        if (usersToDeactivate.isEmpty()) {

            log.debug("No inactive users found for deactivation");
            return;
        }

        log.debug("Found {} inactive users to deactivate", usersToDeactivate.size());

        User superUser = userRepository.findById(1L)
                .orElseThrow(() -> new IllegalStateException("Super admin (id=1) not found"));

        Instant deactivatedAt = Instant.now();
        int deactivatedCount = 0;
        int skippedCount = 0;

        for (User user : usersToDeactivate) {
            try {
                // проверка (на случай race condition)
                if (user.getDeletedAt() != null ||
                        user.getAnonymizedAt() != null ||
                        user.getDeletionReason() != null) {
                    log.debug("User {} (uuid: {}) already deactivated. Skipping.",
                            user.getId(), user.getUuidId());
                    skippedCount++;
                    continue;
                }

                user
                        .setDeletedAt(deactivatedAt)
                        .setDeletionReason(DeletionReason.NO_ACTIVITY)
                        .setDeletedBy(superUser);

                userCacheService.evictProfileCache(user.getUuidId());

                applicationEventPublisher.publishEvent(
                        new UserEvents.UserDeletedEvent(user.getId())
                );

                deactivatedCount++;
                log.debug("User {} (uuid: {}) deactivated due to inactivity",
                        user.getId(), user.getUuidId());

            } catch (Exception e) {
                log.error("Failed to deactivate user {}: {}", user.getId(), e.getMessage(), e);
                // Продолжаем с остальными пользователями
            }
        }

        log.info("Deactivation completed. Deactivated: {}, Skipped: {}, Total: {}",
                deactivatedCount, skippedCount, usersToDeactivate.size());
    }

    private void setAnonymizedUser(User user) {

        user
                .setAnonymizedAt(Instant.now())
                .setPhoneEncrypted(null)
                .setPhoneIv(null)
                .setPhoneHash(null)
                .setName(null)
                .setGender(null)
                .setBirthDate(null)
                .setMainCity(null)
                .setEmailEncrypted(null)
                .setEmailIv(null)
                .setEmailHash(null)
                .setPasswordHash(null)
                .setAvatar(null)
                .setProfileVersion(null)
                .setPhotoAccessVersion(null)
                .setBalance(0)
                .setReadinessStatuses(null)
                .setReadinessStatusesSetAt(null)
                .setAboutMe(null)
                .setAboutPartner(null)
                .setPartnerAgeFrom(18)
                .setPartnerAgeTo(99)
                .setGoal(null)
                .setLanguages(null)
                .setInterests(null)
                .setProfessions(null)
                .setChildren(null)
                .setSmoking(null)
                .setAlcohol(null)
                .setPets(null)
                .setPremium(null)
                .setLastActive(0L)
                .setHideFromUnregistered(false)
                .setRespectMyAgeRange(false)
                .setNotifyMessages(false)
                .setNotifyGuests(false)
                .setNotifyGifts(false)
                .setIncognito(false)
                .setUserPhotos(null)
                .setGifts(null)
                .setVerified(false)
                .setVideoAnswers(null);
    }

}
