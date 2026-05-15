package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.UserAppealRequestService;
import com.spandev.dating.entity.Moderation;
import com.spandev.dating.entity.PhotoDescriptionModeration;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.UserField;
import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.events.PendingDescriptionCountChangedEvent;
import com.spandev.dating.events.PendingPhotosCountChangedEvent;
import com.spandev.dating.events.PendingTextsCountChangedEvent;
import com.spandev.dating.repository.ModerationRepository;
import com.spandev.dating.repository.PhotoDescriptionModerationRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.UserCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

import static com.spandev.dating.constant.RedisKey.FIELDS_MODERATION_STATS;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserAppealRequestServiceImpl implements UserAppealRequestService {

    private final ModerationRepository moderationRepository;

    private final PhotoDescriptionModerationRepository photoDescriptionModerationRepository;

    private final UserPhotoRepository photoRepository;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void fieldAppealRequest(User currentUser, String fieldName) {

        UserField field = UserField.fromCamelName(fieldName);

        Optional<Moderation> optModeration = moderationRepository.findByUserIdAndFieldName(currentUser.getId(), field);
        if (optModeration.isPresent()) {

            Moderation moderation = optModeration.get();
            if (
                    !moderation.getAiVerdict().equals(AiModerationVerdict.CLEAN) &&
                            moderation.getHumanVerdict() == null &&
                            !AppealStatus.PENDING.equals(moderation.getAppealStatus())
            ) {

                moderation
                        .setAppealStatus(AppealStatus.PENDING)
                        .setFinalStatus(FinalModerationStatus.PENDING);

                String cacheKey = FIELDS_MODERATION_STATS + currentUser.getUuidId();
                userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
                eventPublisher.publishEvent(new PendingTextsCountChangedEvent());
            }
        }
    }

    @Override
    @Transactional
    public void photoDescriptionAppealRequest(User currentUser, Long photoId) {

        Optional<PhotoDescriptionModeration> optModeration = photoDescriptionModerationRepository.findByUserPhotoId(photoId);
        if (optModeration.isPresent()) {

            PhotoDescriptionModeration moderation = optModeration.get();
            if (
                    !moderation.getAiVerdict().equals(AiModerationVerdict.CLEAN) &&
                            moderation.getHumanVerdict() == null &&
                            !AppealStatus.PENDING.equals(moderation.getAppealStatus())
            ) {

                moderation
                        .setAppealStatus(AppealStatus.PENDING)
                        .setFinalStatus(FinalModerationStatus.PENDING);

                String cacheKey = USER_PHOTO_URL_KEY + currentUser.getUuidId();
                userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
                eventPublisher.publishEvent(new PendingDescriptionCountChangedEvent());
            }
        }

    }

    /**
     * С фронта не вызывается пока не будет автомодерации
     */
    @Override
    @Transactional
    public void photoAppealRequest(User currentUser, Long photoId) {

        Optional<UserPhoto> optPhoto = photoRepository.findById(photoId);
        if (optPhoto.isPresent()) {

            UserPhoto photo = optPhoto.get();
            if (
                    !photo.getAiVerdict().equals(AiModerationVerdict.CLEAN) &&
                            photo.getHumanVerdict() == null &&
                            !AppealStatus.PENDING.equals(photo.getAppealStatus())
            ) {

                photo
                        .setAppealStatus(AppealStatus.PENDING)
                        .setFinalStatus(FinalModerationStatus.PENDING);

                String cacheKey = USER_PHOTO_URL_KEY + currentUser.getUuidId();
                userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
                eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());
            }
        }
    }
}