package com.spandev.dating.scheduler;

import com.spandev.dating.entity.User;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.repository.AutoPortraitRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.repository.VideoAnswerRepository;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.util.HmacUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    private final AutoPortraitRepository portraitRepository;

    private final VideoAnswerRepository videoAnswerRepository;

    private final HmacUtil hmacUtil;

    private final MinioService minioService;

    private final ApplicationEventPublisher applicationEventPublisher;

    /**
     * Метод анонимизирует пользователей, которые были переведены в статус softDeleted
     * более 30 минут назад. Так же удаляются фото и видео из MinIO и данные из ES
     */
    @Scheduled(cron = "${app.user-cleaner-cron}")
    @Transactional
    public void cleanUsers() {

        log.info("Анонимизирую пользователей, переведённых в статус softDeleted более 30 минут назад");
        Instant delPoint = Instant.now().minus(30, ChronoUnit.MINUTES);

        List<User> usersToDel = userRepository.findAllToAnonymize(delPoint);

        List<String> minioDirs = new ArrayList<>();
        List<Long> userIds = new ArrayList<>();

        for (User user : usersToDel) {

            minioDirs.add(hmacUtil.hmacForDefault(user.getUuidId().toString()));
            userIds.add(user.getId());

            setAnonymizedUser(user);
        }

        userPhotoRepository.deleteAllByUserIn(userIds);
        portraitRepository.deleteAllByUserIn(userIds);
        videoAnswerRepository.deleteAllByUserIn(userIds);

        for (int i = 0; i < minioDirs.size(); i++) {

            // Delete data from ES and MinIO
            applicationEventPublisher.publishEvent(new UserEvents.UserDeletedEvent(userIds.get(i)));
            minioService.deleteUserData(minioDirs.get(i));
        }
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
                .setPartnerAgeFrom(0)
                .setPartnerAgeTo(0)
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
                .setNotifyLikes(false)
                .setNotifyGifts(false)
                .setIncognito(false)
                .setUserPhotos(null)
                .setAutoPortrait(null)
                .setGifts(null)
                .setVideoAnswers(null);
    }

}
