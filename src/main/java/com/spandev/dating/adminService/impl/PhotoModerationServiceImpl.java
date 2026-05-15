package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.PhotoModerationService;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.moderation.photo.PhotoResult;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import com.spandev.dating.events.PendingPhotosCountChangedEvent;
import com.spandev.dating.events.UrlUpdateNeededEvent;
import com.spandev.dating.events.UserEvents;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.MinioService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.APPROVE;
import static com.spandev.dating.constant.Constants.REJECT;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoModerationServiceImpl implements PhotoModerationService {

    private final UserPhotoRepository photoRepository;

    private final ApplicationEventPublisher eventPublisher;

    private final MinioService minioService;

    private final HmacUtil hmacUtil;

    private final UserCacheService userCacheService;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Override
    public PhotoResult moderate(Long photoId, byte[] content) {

        return null;
    }

    @Override
    public ServerResponse<Integer> getCntItemsToModerate() {

        int cntToModerate = photoRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        return new ServerResponse<Integer>().setPayload(cntToModerate).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public ServerResponse<PendingItemDto> getPhotoToModerate(User currentUser) {

        Optional<UserPhoto> optNext = photoRepository.findNextForModeration();
        if (optNext.isEmpty()) {

            // Фото для модерации нет
            return new ServerResponse<PendingItemDto>().setPayload(null).setStatus(Status.SUCCESS);
        }

        Instant lockedAt = Instant.now();
        UserPhoto photo = optNext.get();
        photo
                .setLockedBy(currentUser)
                .setLockedAt(lockedAt);
        User user = photo.getUser();

        String cropName = PhotoSize.ORIGIN.getName() + photo.getExtension();
        String rootDir = hmacUtil.sha256(String.valueOf(user.getUuidId()));
        String obj = rootDir + "/" + photo.getDir() + "/" + cropName;
        String urlToModerate = minioService.generatePresignedUrl(userPhotosBucket, obj, urlTtl);

        PendingItemDto dto = new PendingItemDto()
                .setModerationId(photo.getId())
                .setGender(user.getGender().getId())
                .setUserName(user.getName())
                .setUserAge((int) ChronoUnit.YEARS.between(user.getBirthDate(), LocalDate.now()))
                .setContent(urlToModerate)
                .setLockedAt(lockedAt.getEpochSecond());

        eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());

        return new ServerResponse<PendingItemDto>().setPayload(dto).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void handleModeratePhoto(User currentUser, PendingItemDto itemDto, String decision) {

        Optional<UserPhoto> optPhoto =
                photoRepository.findByIdWithUser(itemDto.getModerationId());

        if (optPhoto.isEmpty()) return;

        UserPhoto photo = optPhoto.get();
        User user = photo.getUser();

        FinalModerationStatus finalStatus = null;
        HumanModerationVerdict verdict = null;

        if (APPROVE.equals(decision)) {

            finalStatus = FinalModerationStatus.APPROVED;
            verdict = HumanModerationVerdict.APPROVED;
        } else if (REJECT.equals(decision)) {

            finalStatus = FinalModerationStatus.REJECTED;
            verdict = HumanModerationVerdict.REJECTED;
        }

        AppealStatus appealStatus = photo.getAppealStatus() != null ? AppealStatus.RESOLVED : null;

        photo
                .setAppealStatus(appealStatus)
                .setFinalStatus(finalStatus)
                .setHumanCheckedAt(Instant.now())
                .setHumanVerdict(verdict)
                .setHumanModerator(currentUser)
                .setLockedAt(null)
                .setLockedBy(null);

        if (APPROVE.equals(decision)) {

            int currentPhotoVersion = user.getPhotoAccessVersion();
            user
                    .setPhotoAccessVersion(currentPhotoVersion + 1)
                    .setVerified(true);

            boolean hasOtherVerifiedPhotos = hasOtherVerifiedPhotos(user, photo);
            if (!hasOtherVerifiedPhotos) {

                photo.setIsAvatar(true);
                user.setAvatar(photo.getDir());
                eventPublisher.publishEvent(new UserEvents.UserCreatedEvent(user.getId()));
            } else {

                eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
            }
        }

        UUID userUuid = user.getUuidId();
        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        userCacheService.evictProfileCache(userUuid);
        eventPublisher.publishEvent(new UrlUpdateNeededEvent().setPhotoId(photo.getId()));
    }

    @Override
    @Transactional
    public void revokeLastDecision(PendingItemDto itemDto) {

        Optional<UserPhoto> optPhoto =
                photoRepository.findByIdWithUser(itemDto.getModerationId());

        if (optPhoto.isEmpty()) return;

        UserPhoto photo = optPhoto.get();
        User user = photo.getUser();
        AppealStatus appealStatus = photo.getAppealStatus() != null ? AppealStatus.PENDING : null;

        photo
                .setAppealStatus(appealStatus)
                .setFinalStatus(FinalModerationStatus.PENDING)
                .setHumanModerator(null)
                .setHumanCheckedAt(null)
                .setHumanVerdict(null)
                .setLockedAt(null)
                .setLockedBy(null);

        int currentPhotoVersion = user.getPhotoAccessVersion();
        user.setPhotoAccessVersion(currentPhotoVersion + 1);

        boolean hasOtherVerifiedPhotos = hasOtherVerifiedPhotos(user, photo);

        if (!hasOtherVerifiedPhotos) {

            user.setVerified(false);
            eventPublisher.publishEvent(new UserEvents.UserDeletedEvent(user.getId()));
        } else {

            if (photo.getIsAvatar()) {

                Long userId = user.getId();
                String ava = user.getAvatar();
                FinalModerationStatus status = FinalModerationStatus.APPROVED;
                UserPhoto newMainPhoto = photoRepository.findFirstByUserAndFinalStatusNotMain(userId, ava, status);
                photoRepository.clearAvatarForUser(userId);

                user.setAvatar(newMainPhoto.getDir());
                newMainPhoto.setIsAvatar(true);
            }
            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
        }

        UUID userUuid = user.getUuidId();
        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        userCacheService.evictProfileCache(userUuid);

        eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());
        eventPublisher.publishEvent(new UrlUpdateNeededEvent().setPhotoId(photo.getId()));
    }

    private boolean hasOtherVerifiedPhotos(User user, UserPhoto photo) {

        return photoRepository
                .countByUserIdAndFinalStatusAndIdNotIn(
                        user.getId(),
                        FinalModerationStatus.APPROVED,
                        List.of(photo.getId())
                ) > 0;
    }
}
