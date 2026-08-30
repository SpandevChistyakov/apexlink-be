package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.PhotoDescriptionModerationService;
import com.spandev.dating.adminService.util.AdminServiceUtil;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionRequest;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionResponse;
import com.spandev.dating.dto.moderation.photoDescription.DescriptionResult;
import com.spandev.dating.dto.moderation.photoDescription.ProcessDescriptionDto;
import com.spandev.dating.entity.PhotoDescriptionModeration;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserPhoto;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.enums.moderation.*;
import com.spandev.dating.events.PendingDescriptionCountChangedEvent;
import com.spandev.dating.events.UrlUpdateNeededEvent;
import com.spandev.dating.events.UserNotificationEvent;
import com.spandev.dating.exception.moderation.ModerationNotFoundException;
import com.spandev.dating.exception.photo.PhotoNotFoundException;
import com.spandev.dating.feign.ModerationClient;
import com.spandev.dating.repository.PhotoDescriptionModerationRepository;
import com.spandev.dating.repository.UserPhotoRepository;
import com.spandev.dating.service.iface.NotificationService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.APPROVE;
import static com.spandev.dating.constant.Constants.REJECT;
import static com.spandev.dating.constant.RedisKey.USER_PHOTO_URL_KEY;

@Slf4j
@Service
@RequiredArgsConstructor
public class PhotoDescriptionModerationServiceImpl implements PhotoDescriptionModerationService {

    private final ModerationClient client;

    private final ApplicationEventPublisher eventPublisher;

    private final PhotoDescriptionModerationRepository moderationRepository;

    private final AdminServiceUtil adminServiceUtil;

    private final HmacUtil hmacUtil;

    private final UserPhotoRepository photoRepository;

    private final UserCacheService userCacheService;

    private final NotificationService notificationService;

    private final AdminServiceUtil serviceUtil;

    /**
     * Модерирует описание фото. Возвращает DescriptionResult.
     */
    @Override
    @Transactional
    public DescriptionResult moderate(Long userPhotoId, String content) {

        if (content == null || content.isBlank()) {
            moderationRepository.deleteByUserPhotoId(userPhotoId);
            eventPublisher.publishEvent(new PendingDescriptionCountChangedEvent());
            return null;
        }

        DescriptionRequest request = new DescriptionRequest(userPhotoId, content);
        DescriptionResponse response = client.moderatePhotoDescription(request);
        DescriptionResult result = response.result();

        saveModerationRecord(result, content);
        eventPublisher.publishEvent(new PendingDescriptionCountChangedEvent());

        return result;
    }

    @Override
    public ServerResponse<Integer> getCntItemsToModerate() {

        int cntToModerate = moderationRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        log.info("Количество описаний фото: {}", cntToModerate);
        return new ServerResponse<Integer>().setPayload(cntToModerate).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public ServerResponse<PendingItemDto> getDescriptionToModerate(User currentUser) {

        Optional<PhotoDescriptionModeration> optNext = moderationRepository.findNextForModeration();

        if (optNext.isEmpty()) {
            return new ServerResponse<PendingItemDto>().setPayload(null).setStatus(Status.SUCCESS);
        }

        Instant lockedAt = Instant.now();
        PhotoDescriptionModeration item = optNext.get();
        item
                .setLockedBy(currentUser)
                .setLockedAt(lockedAt);

        PhotoDescriptionModeration withPhoto = moderationRepository.findByIdWithUserPhoto(item.getId())
                .orElseThrow(ModerationNotFoundException::new);
        UserPhoto photo = withPhoto.getUserPhoto();

        PendingItemDto dto = new PendingItemDto()
                .setModerationId(item.getId())
                .setContentHash(item.getContentHash())
                .setContent(photo.getDescription())
                .setLockedAt(lockedAt.getEpochSecond());

        eventPublisher.publishEvent(new PendingDescriptionCountChangedEvent());

        return new ServerResponse<PendingItemDto>().setPayload(dto).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void handleModerateDescription(User currentUser, PendingItemDto itemDto) {

        Optional<PhotoDescriptionModeration> optModeration =
                moderationRepository.findByIdWithUserPhotoAndUser(itemDto.getModerationId());

        if (optModeration.isEmpty() || textChanged(itemDto, optModeration.get())) {

            return;
        }

        PhotoDescriptionModeration moderation = optModeration.get();
        FinalModerationStatus finalStatus = null;
        HumanModerationVerdict verdict = null;

        if (APPROVE.equals(itemDto.getDecision())) {

            finalStatus = FinalModerationStatus.APPROVED;
            verdict = HumanModerationVerdict.APPROVED;
        } else if (REJECT.equals(itemDto.getDecision())) {

            finalStatus = FinalModerationStatus.REJECTED;
            verdict = HumanModerationVerdict.REJECTED;
        }

        AppealStatus appealStatus = moderation.getAppealStatus() != null ? AppealStatus.RESOLVED : null;

        moderation
                .setAppealStatus(appealStatus)
                .setFinalStatus(finalStatus)
                .setHumanCheckedAt(Instant.now())
                .setHumanVerdict(verdict)
                .setHumanModerator(currentUser)
                .setLockedAt(null)
                .setLockedBy(null)
                .setUpdatedAt(Instant.now());

        User user = moderation.getUserPhoto().getUser();

        serviceUtil.handleNotification(itemDto, user, NotificationType.PHOTO_DESCRIPTION_REJECTED);

        int currentPhotoVersion = user.getPhotoAccessVersion();
        user.setPhotoAccessVersion(currentPhotoVersion + 1);

        UUID userUuid = user.getUuidId();
        String cacheKey = USER_PHOTO_URL_KEY + userUuid;

        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        userCacheService.evictProfileCache(userUuid);
        userCacheService.evictNotificationsCntCache(userUuid);
        eventPublisher.publishEvent(
                new UrlUpdateNeededEvent()
                        .setDescriptionModerationId(itemDto.getModerationId())
        );
    }

    @Override
    @Transactional
    public void revokeLastDecision(PendingItemDto text) {

        Optional<PhotoDescriptionModeration> optModeration =
                moderationRepository.findByIdWithUserPhotoAndUser(text.getModerationId());

        if (optModeration.isEmpty() || textChanged(text, optModeration.get())) {

            return;
        }

        PhotoDescriptionModeration moderation = optModeration.get();
        AppealStatus appealStatus = moderation.getAppealStatus() != null ? AppealStatus.PENDING : null;

        moderation
                .setAppealStatus(appealStatus)
                .setFinalStatus(FinalModerationStatus.PENDING)
                .setHumanModerator(null)
                .setHumanCheckedAt(null)
                .setHumanVerdict(null)
                .setLockedAt(null)
                .setLockedBy(null)
                .setUpdatedAt(Instant.now());

        User user = moderation.getUserPhoto().getUser();
        UUID userUuid = user.getUuidId();
        int currentPhotoVersion = user.getPhotoAccessVersion();
        user.setPhotoAccessVersion(currentPhotoVersion + 1);

        String cacheKey = USER_PHOTO_URL_KEY + userUuid;
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);
        userCacheService.evictProfileCache(userUuid);

        eventPublisher.publishEvent(new PendingDescriptionCountChangedEvent());
        eventPublisher.publishEvent(
                new UrlUpdateNeededEvent()
                        .setDescriptionModerationId(text.getModerationId())
        );
    }

    @Override
    @Transactional
    public ServerResponse<Void> processDescription(ProcessDescriptionDto request, User currentUser) {

        Optional<PhotoDescriptionModeration> optModeration = moderationRepository.findByPhotoIdWithUserPhotoAndUser(request.getPhotoId());
        if (optModeration.isEmpty()) {

            return new ServerResponse<Void>().setStatus(Status.PHOTO_DESCRIPTION_NOT_FOUND);
        }

        PhotoDescriptionModeration moderation = optModeration.get();
        String descriptionHash = hmacUtil.sha256(request.getContent());
        if (!moderation.getContentHash().equals(descriptionHash)) {

            return new ServerResponse<Void>().setStatus(Status.PHOTO_DESCRIPTION_WAS_CHANGED);
        }

        FinalModerationStatus finalStatus = getStatus(request);
        moderation
                .setHumanModerator(currentUser)
                .setFinalStatus(finalStatus)
                .setHumanCheckedAt(Instant.now());

        User user = moderation.getUserPhoto().getUser();
        String cacheKey = USER_PHOTO_URL_KEY + user.getUuidId();
        userCacheService.deleteByKeyFromRedisTemplate(cacheKey);

        int photoAccessVersion = user.getPhotoAccessVersion();
        user.setPhotoAccessVersion(photoAccessVersion + 1);
        userCacheService.evictProfileCache(user.getUuidId());
        userCacheService.evictNotificationsCntCache(user.getUuidId());
        handleNotification(request, finalStatus, user);

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    private FinalModerationStatus getStatus(ProcessDescriptionDto request) {

        if (Operation.BLOCK.toString().equals(request.getOperation())) {

            return FinalModerationStatus.REJECTED;
        } else if (Operation.UNBLOCK.toString().equals(request.getOperation())) {

            return FinalModerationStatus.APPROVED;
        } else {

            log.error("Ошибка! Неизвестная операция: {}", request.getOperation());
            throw new IllegalArgumentException("Неизвестная операция");
        }
    }

    private void handleNotification(ProcessDescriptionDto request, FinalModerationStatus status, User user) {

        if (FinalModerationStatus.REJECTED.equals(status)) {

            saveNewNotification(request, user);
            publishDescriptionRejectedEvent(user);
        }
    }

    private void saveNewNotification(ProcessDescriptionDto request, User user) {

        notificationService.saveNewNotification(
                user,
                NotificationType.PHOTO_DESCRIPTION_REJECTED,
                request.getBlockReason().getId(),
                request.getContent(),
                request.getStaffComment()
        );
    }

    private void publishDescriptionRejectedEvent(User user) {

        UserNotificationEvent event = new UserNotificationEvent().setRecipientUuid(user.getUuidId());
        eventPublisher.publishEvent(event);
    }

    private void saveModerationRecord(DescriptionResult result, String content) {

        PhotoDescriptionModeration record =
                moderationRepository.findByUserPhotoId(result.userPhotoId()).orElseGet(PhotoDescriptionModeration::new);

        String newContentHash = hmacUtil.sha256(content);

        // Если запись уже была
        if (record.getContentHash() != null) {

            // Если content не изменился, просто возвращаем управление
            if (newContentHash.equals(record.getContentHash())) {

                return;
            }
        }

        AiModerationVerdict verdict = AiModerationVerdict.fromCode(result.aiVerdict());
        FinalModerationStatus finalStatus = adminServiceUtil.getFinalStatus(verdict);

        record
                .setUserPhoto(getPhoto(result.userPhotoId()))
                .setContentHash(newContentHash)
                .setAiVerdict(verdict)
                .setAiScore(BigDecimal.valueOf(result.aiScore()))
                .setAiCheckedAt(Instant.now())
                .setHumanVerdict(null)
                .setHumanCheckedAt(null)
                .setHumanModerator(null)
                .setLockedBy(null)
                .setLockedAt(null)
                .setAppealStatus(null)
                .setFinalStatus(finalStatus);

        moderationRepository.save(record);
    }

    private UserPhoto getPhoto(Long photoId) {

        return photoRepository.findById(photoId).orElseThrow(PhotoNotFoundException::new);
    }

    private boolean textChanged(PendingItemDto text, PhotoDescriptionModeration moderation) {

        return !text.getContentHash().equals(moderation.getContentHash());
    }
}
