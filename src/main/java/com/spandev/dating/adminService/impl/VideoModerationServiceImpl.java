package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.VideoModerationService;
import com.spandev.dating.adminService.util.AdminServiceUtil;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.moderation.video.ProcessVideoDto;
import com.spandev.dating.dto.moderation.video.VideoResult;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.VideoAnswer;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import com.spandev.dating.enums.moderation.Operation;
import com.spandev.dating.events.PendingVideosCountChangedEvent;
import com.spandev.dating.events.UserNotificationEvent;
import com.spandev.dating.events.VideoModeratedEvent;
import com.spandev.dating.repository.VideoAnswerRepository;
import com.spandev.dating.service.iface.NotificationService;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.CacheUtil;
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
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.APPROVE;
import static com.spandev.dating.constant.Constants.REJECT;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoModerationServiceImpl implements VideoModerationService {

    private final VideoAnswerRepository videoRepository;

    private final S3StorageService storageService;

    private final HmacUtil hmacUtil;

    private final UserCacheService userCacheService;

    private final ApplicationEventPublisher eventPublisher;

    private final CacheUtil cacheUtil;

    private final NotificationService notificationService;

    private final AdminServiceUtil serviceUtil;

    @Value("${app.cache.video-url-ttl}")
    private int urlTtl;

    @Value("${app.minio.user.videos.bucket}")
    private String userVideosBucket;

    @Override
    public VideoResult moderate(Long videoId, byte[] content) {

        // TODO Когда будет автомодерация
        return null;
    }

    @Override
    public ServerResponse<Integer> getCntItemsToModerate() {

        int cntToModerate = videoRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        return new ServerResponse<Integer>().setPayload(cntToModerate).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public ServerResponse<PendingItemDto> getVideoToModerate(User currentUser) {

        Optional<VideoAnswer> optNext = videoRepository.findNextForModeration();
        if (optNext.isEmpty()) {

            // Видео для модерации нет
            return new ServerResponse<PendingItemDto>().setPayload(null).setStatus(Status.SUCCESS);
        }
        Instant lockedAt = Instant.now();
        VideoAnswer video = optNext.get();
        video
                .setLockedBy(currentUser)
                .setLockedAt(lockedAt);
        User user = video.getUser();

        String rootDir = hmacUtil.sha256(String.valueOf(user.getUuidId()));
        String obj = rootDir + "/" + video.getFileName();
        String urlToModerate = storageService.generatePresignedUrl(userVideosBucket, obj, urlTtl);

        PendingItemDto dto = new PendingItemDto()
                .setModerationId(video.getId())
                .setGender(user.getGender().getId())
                .setUserName(user.getName())
                .setUserAge((int) ChronoUnit.YEARS.between(user.getBirthDate(), LocalDate.now()))
                .setContent(urlToModerate)
                .setLockedAt(lockedAt.getEpochSecond());

        eventPublisher.publishEvent(new PendingVideosCountChangedEvent());

        return new ServerResponse<PendingItemDto>().setPayload(dto).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void handleModerateVideo(User currentUser, PendingItemDto itemDto) {

        Optional<VideoAnswer> optVideo =
                videoRepository.findByIdWithUser(itemDto.getModerationId());

        if (optVideo.isEmpty()) return;

        VideoAnswer video = optVideo.get();

        FinalModerationStatus finalStatus = setFinalStatus(itemDto.getDecision());
        HumanModerationVerdict verdict = setVerdict(itemDto.getDecision());
        setVideo(video, finalStatus, verdict, currentUser);

        User user = video.getUser();

        serviceUtil.handleNotification(itemDto, user, NotificationType.VIDEO_REJECTED);

        cacheUtil.evictVideoCache(user.getUuidId());
        userCacheService.evictNotificationsCntCache(user.getUuidId());
        eventPublisher.publishEvent(
                new VideoModeratedEvent()
                        .setUserUuid(user.getUuidId())
                        .setVideoId(video.getId())
                        .setFinalStatus(finalStatus)
        );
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

    private void setVideo(
            VideoAnswer video,
            FinalModerationStatus finalStatus,
            HumanModerationVerdict verdict,
            User currentUser
    ) {

        AppealStatus appealStatus = video.getAppealStatus() != null ? AppealStatus.RESOLVED : null;

        video
                .setAppealStatus(appealStatus)
                .setFinalStatus(finalStatus)
                .setHumanCheckedAt(Instant.now())
                .setHumanVerdict(verdict)
                .setHumanModerator(currentUser)
                .setLockedAt(null)
                .setLockedBy(null);
    }

    @Override
    @Transactional
    public void revokeLastDecision(PendingItemDto itemDto) {

        Optional<VideoAnswer> optVideo =
                videoRepository.findByIdWithUser(itemDto.getModerationId());

        if (optVideo.isEmpty()) return;

        VideoAnswer video = optVideo.get();
        AppealStatus appealStatus = video.getAppealStatus() != null ? AppealStatus.PENDING : null;

        video
                .setAppealStatus(appealStatus)
                .setFinalStatus(FinalModerationStatus.PENDING)
                .setHumanModerator(null)
                .setHumanCheckedAt(null)
                .setHumanVerdict(null)
                .setLockedAt(null)
                .setLockedBy(null);

        User user = video.getUser();
        cacheUtil.evictVideoCache(user.getUuidId());
        eventPublisher.publishEvent(new PendingVideosCountChangedEvent());
        eventPublisher.publishEvent(
                new VideoModeratedEvent()
                        .setUserUuid(user.getUuidId())
                        .setVideoId(video.getId())
                        .setFinalStatus(FinalModerationStatus.PENDING)
        );
    }

    @Override
    @Transactional
    public ServerResponse<Void> processVideo(ProcessVideoDto request, User currentUser) {

        Optional<VideoAnswer> optVideo = videoRepository.findByVideoHash(request.getVideoHash());
        if (optVideo.isPresent()) {

            ServerResponse<Void> response;
            VideoAnswer answer = optVideo.get();
            User videoOwner = answer.getUser();
            UUID userUuid = videoOwner.getUuidId();

            // Проверка, что видео принадлежит указанному пользователю
            if (!Objects.equals(userUuid, request.getUserUuid())) {

                return new ServerResponse<Void>().setStatus(Status.VIDEO_USER_MISMATCH);
            }

            if (FinalModerationStatus.PENDING.equals(answer.getFinalStatus())) {

                log.warn("Video is in pending mode. Video ID {}", answer.getId());
                return new ServerResponse<Void>().setStatus(Status.VIDEO_IS_PENDING);
            }

            answer
                    .setHumanCheckedAt(Instant.now())
                    .setHumanModerator(currentUser);

            if (Operation.UNBLOCK.equals(request.getOperation())) {

                response = processUnblockVideo(answer, userUuid);
            } else if (Operation.BLOCK.equals(request.getOperation())) {

                response = processBlockVideo(answer, videoOwner, request);
            } else {

                return new ServerResponse<Void>().setStatus(Status.UNKNOWN_OPERATION);
            }

            return response;
        }

        // Пока модератор изучал данные, пользователь успел удалить / перезалить видео
        return new ServerResponse<Void>().setStatus(Status.VIDEO_NOT_FOUND_MUST_BE_DELETED);
    }

    private ServerResponse<Void> processBlockVideo(VideoAnswer answer, User videoOwner, ProcessVideoDto request) {

        if (FinalModerationStatus.REJECTED.equals(answer.getFinalStatus())) {

            log.warn("Video is already rejected. Video ID {}", answer.getId());
            return new ServerResponse<Void>().setStatus(Status.VIDEO_ALREADY_BLOCKED);
        }

        answer
                .setHumanVerdict(HumanModerationVerdict.REJECTED)
                .setFinalStatus(FinalModerationStatus.REJECTED);

        handleNotification(request, videoOwner);

        UUID userUuid = videoOwner.getUuidId();
        log.info("Video blocked. Video ID {}, User UUID {}", answer.getId(), userUuid);
        clearUserCache(userUuid);
        userCacheService.evictNotificationsCntCache(userUuid);
        return new ServerResponse<Void>().setStatus(Status.VIDEO_BLOCKED);
    }

    private void handleNotification(ProcessVideoDto request, User videoOwner) {

        saveNewNotification(request, videoOwner);
        publishVideoRejectedEvent(videoOwner);
    }

    private void saveNewNotification(ProcessVideoDto request, User videoOwner) {

        log.debug("About to save notification. Video rejected. Owner: {}", videoOwner.getUuidId());
        notificationService.saveNewNotification(
                videoOwner,
                NotificationType.VIDEO_REJECTED,
                request.getBlockReason().getId(),
                null,
                request.getStaffComment()
        );
    }

    private void publishVideoRejectedEvent(User videoOwner) {

        log.debug("About to publish event. Video rejected. Owner: {}", videoOwner.getUuidId());
        UserNotificationEvent event = new UserNotificationEvent().setRecipientUuid(videoOwner.getUuidId());
        eventPublisher.publishEvent(event);
    }

    private ServerResponse<Void> processUnblockVideo(VideoAnswer answer, UUID userUuid) {

        if (FinalModerationStatus.APPROVED.equals(answer.getFinalStatus())) {

            log.warn("Video is already approved. Video ID {}", answer.getId());
            return new ServerResponse<Void>().setStatus(Status.VIDEO_ALREADY_UNBLOCKED);
        }

        answer
                .setHumanVerdict(HumanModerationVerdict.APPROVED)
                .setFinalStatus(FinalModerationStatus.APPROVED);

        log.info("Video unblocked. Video ID {}, User UUID {}", answer.getId(), userUuid);
        clearUserCache(userUuid);
        return new ServerResponse<Void>().setStatus(Status.VIDEO_UNBLOCKED);
    }

    private void clearUserCache(UUID userUuid) {

        log.debug("Deleting user profile cache and video cache after video processing. User UUID {}", userUuid);
        userCacheService.evictProfileCache(userUuid);
        userCacheService.evictVideoCache(userUuid);
    }
}
