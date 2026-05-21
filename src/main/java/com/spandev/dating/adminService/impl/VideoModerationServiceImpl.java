package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.VideoModerationService;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.dto.moderation.video.VideoResult;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.VideoAnswer;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import com.spandev.dating.events.PendingVideosCountChangedEvent;
import com.spandev.dating.events.VideoModeratedEvent;
import com.spandev.dating.repository.VideoAnswerRepository;
import com.spandev.dating.service.iface.MinioService;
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
import java.util.Optional;

import static com.spandev.dating.constant.Constants.APPROVE;
import static com.spandev.dating.constant.Constants.REJECT;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoModerationServiceImpl implements VideoModerationService {

    private final VideoAnswerRepository videoRepository;

    private final MinioService minioService;

    private final HmacUtil hmacUtil;

    private final ApplicationEventPublisher eventPublisher;

    private final CacheUtil cacheUtil;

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
        String urlToModerate = minioService.generatePresignedUrl(userVideosBucket, obj, urlTtl);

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
    public void handleModerateVideo(User currentUser, PendingItemDto itemDto, String decision) {

        Optional<VideoAnswer> optVideo =
                videoRepository.findByIdWithUser(itemDto.getModerationId());

        if (optVideo.isEmpty()) return;

        VideoAnswer video = optVideo.get();

        FinalModerationStatus finalStatus = setFinalStatus(decision);
        HumanModerationVerdict verdict = setVerdict(decision);
        setVideo(video, finalStatus, verdict, currentUser);

        User user = video.getUser();
        cacheUtil.evictVideoCache(user.getUuidId());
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
}
