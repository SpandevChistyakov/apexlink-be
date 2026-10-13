package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.PhotoModerationService;
import com.spandev.dating.adminService.util.AdminServiceUtil;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.moderation.photo.BlockPhotoDto;
import com.spandev.dating.dto.moderation.photo.PhotoResult;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.enums.PhotoSize;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import com.spandev.dating.events.*;
import com.spandev.dating.exception.photo.PhotoNotFoundException;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.NotificationService;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.iface.UserPhotoService;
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
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.*;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoModerationServiceImpl implements PhotoModerationService {

    private final UserPhotoRepository photoRepository;

    private final UserPhotoService photoService;

    private final ApplicationEventPublisher eventPublisher;

    private final S3StorageService storageService;

    private final HmacUtil hmacUtil;

    private final NotificationService notificationService;

    private final UserCacheService userCacheService;

    private final AdminServiceUtil serviceUtil;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

    @Value("${app.minio.user.photos.bucket}")
    private String userPhotosBucket;

    @Override
    public PhotoResult moderate(Long photoId, byte[] content) {

        // TODO Когда будет автомодерация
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
        String urlToModerate = storageService.generatePresignedUrl(userPhotosBucket, obj, urlTtl);

        String verificationPhotoUrl = userCacheService.getVerificationPhotoUrlFromCache(user.getUuidId());
        PendingItemDto dto = new PendingItemDto()
                .setModerationId(photo.getId())
                .setGender(user.getGender().getId())
                .setUserName(user.getName())
                .setUserAge((int) ChronoUnit.YEARS.between(user.getBirthDate(), LocalDate.now()))
                .setContent(urlToModerate)
                .setVerificationPhotoUrl(verificationPhotoUrl)
                .setLockedAt(lockedAt.getEpochSecond());

        eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());

        return new ServerResponse<PendingItemDto>().setPayload(dto).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void handleModeratePhoto(User currentUser, PendingItemDto itemDto) {

        Optional<UserPhoto> optPhoto =
                photoRepository.findByIdWithUser(itemDto.getModerationId());

        if (optPhoto.isEmpty()) return;

        UserPhoto photo = optPhoto.get();
        User user = photo.getUser();

        FinalModerationStatus finalStatus = setFinalStatus(itemDto.getDecision());
        HumanModerationVerdict verdict = setVerdict(itemDto.getDecision());
        photo = setPhoto(photo, finalStatus, verdict, currentUser, itemDto);

        boolean hasOtherApprovedPhotos = hasOtherApprovedPhotos(user, photo);
        int currentPhotoVersion = user.getPhotoAccessVersion();
        if (APPROVE.equals(itemDto.getDecision())) {

            handleApproved(user, currentPhotoVersion, hasOtherApprovedPhotos, photo);
            photo.setVerified(true);
        } else if (REJECT.equals(itemDto.getDecision())) {

            handleRejected(photo, user, hasOtherApprovedPhotos);
            serviceUtil.handleNotification(itemDto, user, NotificationType.PHOTO_REJECTED);
            userCacheService.evictNotificationsCntCache(user.getUuidId());
        } else {

            log.error("Unknown decision type");
            throw new IllegalArgumentException("Unknown decision type");
        }

        clearCache(user);
        eventPublisher.publishEvent(new UrlUpdateNeededEvent().setPhotoId(photo.getId()));
        eventPublisher.publishEvent(new VerificationStatusDtoChangedEvent().setUserUuid(user.getUuidId()));
    }

    private FinalModerationStatus setFinalStatus(String decision) {

        if (APPROVE.equals(decision)) {

            return FinalModerationStatus.APPROVED;
        } else if (REJECT.equals(decision)) {

            return FinalModerationStatus.REJECTED;
        }

        throw new IllegalArgumentException("Unknown decision: " + decision);
    }

    private HumanModerationVerdict setVerdict(String decision) {

        if (APPROVE.equals(decision)) {

            return HumanModerationVerdict.APPROVED;
        } else if (REJECT.equals(decision)) {

            return HumanModerationVerdict.REJECTED;
        }

        throw new IllegalArgumentException("Unknown decision: " + decision);
    }

    private UserPhoto setPhoto(
            UserPhoto photo,
            FinalModerationStatus finalStatus,
            HumanModerationVerdict verdict,
            User currentUser,
            PendingItemDto itemDto
    ) {

        AppealStatus appealStatus = photo.getAppealStatus() != null ? AppealStatus.RESOLVED : null;

        return photo
                .setAppealStatus(appealStatus)
                .setFinalStatus(finalStatus)
                .setHumanCheckedAt(Instant.now())
                .setHumanVerdict(verdict)
                .setHumanModerator(currentUser)
                .setLockedAt(null)
                .setLockedBy(null)
                .setForVerification(itemDto.isForVerification());
    }

    private void handleApproved(User user, int currentPhotoVersion, boolean hasOtherApprovedPhotos, UserPhoto photo) {

        user
                .setPhotoAccessVersion(currentPhotoVersion + 1)
                .setVerified(true);

        if (!hasOtherApprovedPhotos) {

            String ava = user.getAvatar();
            if (!DEFAULT_AVATAR.equals(ava)) {

                UserPhoto actualMain = photoRepository.findByUserAndDir(user, ava).orElseThrow();

                if (!Objects.equals(actualMain.getId(), photo.getId())) {

                    actualMain.setIsAvatar(false);
                    photo.setIsAvatar(true);
                }
            }

            user.setAvatar(photo.getDir());
            eventPublisher.publishEvent(new UserEvents.UserCreatedEvent(user.getId()));
            eventPublisher.publishEvent(new VerifiedStatusChangedEvent().setUserUuid(user.getUuidId()));
        } else {

            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
        }
    }

    private void handleRejected(UserPhoto photo, User user, boolean hasOtherApprovedPhotos) {

        if (photo.getIsAvatar()) {

            photoService.changeMainPhoto(user, "reject");
            user.setPhotoAccessVersion(user.getPhotoAccessVersion() + 1);
        }

        if (!hasOtherApprovedPhotos) {

            // Сюда можем попасть когда модератор одобрил первое фото пользователя ошибочно,
            // затем нажал на отмену и отклонил фото
            eventPublisher.publishEvent(new VerifiedStatusChangedEvent().setUserUuid(user.getUuidId()));
            eventPublisher.publishEvent(new UserEvents.UserDeletedEvent(user.getId()));
        }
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

        boolean hasOtherApprovedPhotos = hasOtherApprovedPhotos(user, photo);

        if (!hasOtherApprovedPhotos) {

            user.setVerified(false);
            eventPublisher.publishEvent(new UserEvents.UserDeletedEvent(user.getId()));
            eventPublisher.publishEvent(new VerifiedStatusChangedEvent().setUserUuid(user.getUuidId()));
        } else {

            if (photo.getIsAvatar()) {

                // Сюда попадаем если модератор одобрил фото (У него есть 10 секунд на отмену последнего решения)
                // Если в течение этих 10 секунд пользователь успевает установить это фото как главное, а после
                // этого модератор отменяет решение. В этом случае попадаем сюда
                Long userId = user.getId();
                FinalModerationStatus status = FinalModerationStatus.APPROVED;
                UserPhoto newMainPhoto = photoRepository.findFirstApprovedPhotoExcluding(userId, photo.getId(), status)
                        .orElseThrow(() -> new IllegalStateException(
                                String.format("No approved photo found for user %d despite hasOtherApprovedPhotos=true", user.getId())
                        ));
                photoRepository.clearAvatarForUser(userId);

                user.setAvatar(newMainPhoto.getDir());
                newMainPhoto.setIsAvatar(true);
            }
            eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
        }

        clearCache(user);

        eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());
        eventPublisher.publishEvent(new UrlUpdateNeededEvent().setPhotoId(photo.getId()));
    }

    @Override
    @Transactional
    public void blockPhoto(BlockPhotoDto blockPhotoDto, User currentUser) {

        Long photoId = blockPhotoDto.getPhotoId();
        UserPhoto photo = photoRepository.findByIdWithUser(photoId).orElseThrow(PhotoNotFoundException::new);
        User user = photo.getUser();

        // Если фото уже заблокировано, просто выходим
        if (FinalModerationStatus.REJECTED.equals(photo.getFinalStatus())) return;

        handlePhotoIfVerified(photo, user);
        handlePhotoIfAvatar(photo, user);

        photo
                .setHumanModerator(currentUser)
                .setIsAvatar(false)
                .setFinalStatus(FinalModerationStatus.REJECTED)
                .setHumanCheckedAt(Instant.now())
                .setHumanVerdict(HumanModerationVerdict.REJECTED);

        int userPhotoVersion = user.getPhotoAccessVersion();
        user.setPhotoAccessVersion(++userPhotoVersion);

        saveNotification(blockPhotoDto, user);
        userCacheService.evictNotificationsCntCache(user.getUuidId());
        publishBlockPhotoEvent(user);
        clearCache(user);

        eventPublisher.publishEvent(
                new UserContentOperationEvent()
                        .setRecipientUuid(user.getUuidId())
                        .setApproved(false)
                        .setId(photo.getId().toString())
                        .setType("photoApproved")
        );
    }

    /**
     * Если фото верифицировано, то при его блокировке должно быть другое
     * верифицированное, иначе профиль теряет статус "Верифицирован"
     */
    private void handlePhotoIfVerified(UserPhoto photo, User user) {

        // для тестовой версии
        if (FinalModerationStatus.APPROVED.equals(photo.getFinalStatus())) {

            boolean userHasOtherApprovedPhoto =
                    photoRepository.hasOtherApprovedPhotos(
                            user.getId(),
                            photo.getId(),
                            FinalModerationStatus.APPROVED);
            if (!userHasOtherApprovedPhoto) {

                user.setVerified(false);
                eventPublisher.publishEvent(
                        new UserVerifiedEvent()
                                .setUuid(user.getUuidId())
                                .setVerified(false)
                );
            }
        }

        // TODO включить на сервере, когда будет интеграция с провайдером
//        if (photo.getVerified()) {
//
//            boolean userHasOtherVerifiedPhoto =
//                    photoRepository.hasOtherVerifiedApprovedPhotos(
//                            user.getId(),
//                            photo.getId(),
//                            FinalModerationStatus.APPROVED);
//            if (!userHasOtherVerifiedPhoto) {
//
//                user.setVerified(false);
//        eventPublisher.publishEvent(
//                new UserVerifiedEvent()
//                        .setUuid(user.getUuidId())
//                        .setVerified(false)
//        );
//            }
//        }
    }

    /**
     * Если это аватар, то должно быть другое APPROVED фото,
     * чтобы установить его как главное, иначе профиль неверифицирован
     */
    private void handlePhotoIfAvatar(UserPhoto photo, User user) {

        if (photo.getIsAvatar()) {

            Optional<UserPhoto> optNewMain = photoRepository.findFirstByUserAndFinalStatusNotMain(
                    user.getId(),
                    user.getAvatar(),
                    FinalModerationStatus.APPROVED);

            if (optNewMain.isPresent()) {

                photoRepository.clearAvatarForUser(user.getId());
                UserPhoto newMain = optNewMain.get();
                user.setAvatar(newMain.getDir());
                newMain.setIsAvatar(true);
                userCacheService.evictUserGalleryUrlsCache(user.getUuidId());
                eventPublisher.publishEvent(new UserEvents.UserUpdatedEvent(user.getId()));
            } else if (user.getVerified()) {

                user.setVerified(false);
                eventPublisher.publishEvent(
                        new UserVerifiedEvent()
                                .setVerified(false)
                                .setUuid(user.getUuidId())
                );
            }
        }
    }

    private void saveNotification(BlockPhotoDto blockPhotoDto, User user) {

        notificationService.saveNewNotification(
                user,
                NotificationType.PHOTO_REJECTED,
                blockPhotoDto.getBlockReason().getId(),
                null,
                blockPhotoDto.getStaffComment()
        );
    }

    private void publishBlockPhotoEvent(User user) {

        UserNotificationEvent event = new UserNotificationEvent().setRecipientUuid(user.getUuidId());
        eventPublisher.publishEvent(event);
    }

    @Override
    @Transactional
    public void unblockPhoto(Long id, User currentUser) {

        UserPhoto photo = photoRepository.findByIdWithUser(id).orElseThrow(PhotoNotFoundException::new);
        User user = photo.getUser();

        Optional<UserPhoto> optMain = photoRepository.findMainPhotoByUserId(user.getId());
        if (optMain.isEmpty()) {

            user.setAvatar(photo.getDir());
            photo.setIsAvatar(true);

//            if (photo.getVerified()) {

            user.setVerified(true);
            eventPublisher.publishEvent(
                    new UserVerifiedEvent()
                            .setUuid(user.getUuidId())
                            .setVerified(true)
            );
//            }
        }

        photo
                .setHumanModerator(currentUser)
                .setFinalStatus(FinalModerationStatus.APPROVED)
                .setHumanCheckedAt(Instant.now())
                .setHumanVerdict(HumanModerationVerdict.APPROVED);

        int userPhotoVersion = user.getPhotoAccessVersion();
        user.setPhotoAccessVersion(++userPhotoVersion);

        clearCache(user);

        eventPublisher.publishEvent(
                new UserContentOperationEvent()
                        .setRecipientUuid(user.getUuidId())
                        .setApproved(true)
                        .setId(photo.getId().toString())
                        .setType("photoApproved")
        );
    }

    private boolean hasOtherApprovedPhotos(User user, UserPhoto photo) {

        return photoRepository
                .countByUserIdAndFinalStatusAndIdNotIn(
                        user.getId(),
                        FinalModerationStatus.APPROVED,
                        List.of(photo.getId())
                ) > 0;
    }

    private void clearCache(User user) {

        UUID userUuid = user.getUuidId();
        String cacheKey = USER_PHOTO_URL_KEY + userUuid;

        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        userCacheService.evictProfileCache(userUuid);
    }
}
