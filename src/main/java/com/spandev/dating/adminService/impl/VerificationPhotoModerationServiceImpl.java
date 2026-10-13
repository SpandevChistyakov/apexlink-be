package com.spandev.dating.adminService.impl;

import com.spandev.dating.adminService.iface.VerificationPhotoModerationService;
import com.spandev.dating.adminService.util.AdminServiceUtil;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserVerificationPhoto;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.events.PendingPhotosCountChangedEvent;
import com.spandev.dating.events.UpdatePhotoVerificationStatusEvent;
import com.spandev.dating.repository.VerificationPhotoRepository;
import com.spandev.dating.service.iface.S3StorageService;
import com.spandev.dating.service.util.HmacUtil;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

import static com.spandev.dating.constant.Constants.WEBP;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationPhotoModerationServiceImpl implements VerificationPhotoModerationService {

    private final VerificationPhotoRepository verificationPhotoRepository;

    private final S3StorageService storageService;

    private final HmacUtil hmacUtil;

    private final AdminServiceUtil serviceUtil;

    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.cache.photo-url-ttl}")
    private int urlTtl;

    @Value("${app.minio.user.verification_photos.bucket}")
    private String userPhotosBucket;

    @Override
    public ServerResponse<PendingItemDto> getPhotoToModerate(User currentUser) {

        Optional<UserVerificationPhoto> optNext = verificationPhotoRepository.findNextForModeration();
        if (optNext.isEmpty()) {

            // Фото для модерации нет
            return new ServerResponse<PendingItemDto>().setPayload(null).setStatus(Status.SUCCESS);
        }

        UserVerificationPhoto photo = optNext.get();
        User user = photo.getUser();

        String rootDir = hmacUtil.sha256(String.valueOf(user.getUuidId()));
        String obj = rootDir + "/verification_" + user.getUuidId() + "." + WEBP;
        String urlToModerate = storageService.generatePresignedUrl(userPhotosBucket, obj, urlTtl);

        PendingItemDto dto = new PendingItemDto()
                .setModerationId(photo.getId())
                .setGender(user.getGender().getId())
                .setUserName(user.getName())
                .setUserAge((int) ChronoUnit.YEARS.between(user.getBirthDate(), LocalDate.now()))
                .setContent(urlToModerate);

        return new ServerResponse<PendingItemDto>().setPayload(dto).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void handleModeratePhoto(User currentUser, PendingItemDto itemDto) {

        Optional<UserVerificationPhoto> optPhoto =
                verificationPhotoRepository.findByIdWithUser(itemDto.getModerationId());

        if (optPhoto.isEmpty()) return;

        UserVerificationPhoto photo = optPhoto.get();
        User user = photo.getUser();

        UpdatePhotoVerificationStatusEvent event = new UpdatePhotoVerificationStatusEvent()
                .setUuid(user.getUuidId());
        if ("approve".equals(itemDto.getDecision())) {

            user.setPhotoVerificationStatus(1);
            event.setStatus("approved");
            eventPublisher.publishEvent(new PendingPhotosCountChangedEvent());
        } else if ("reject".equals(itemDto.getDecision())) {

            user.setPhotoVerificationStatus(3);
            serviceUtil.handleNotification(itemDto, user, NotificationType.VERIFICATION_PHOTO_REJECTED);
            event.setStatus("rejected");
        }

        eventPublisher.publishEvent(event);
    }
}
