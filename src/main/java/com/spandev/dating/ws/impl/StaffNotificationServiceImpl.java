package com.spandev.dating.ws.impl;

import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.repository.*;
import com.spandev.dating.ws.dto.PendingDescriptionCountPayload;
import com.spandev.dating.ws.dto.PendingPhotosCountPayload;
import com.spandev.dating.ws.dto.PendingTextsCountPayload;
import com.spandev.dating.ws.dto.PendingVideosCountPayload;
import com.spandev.dating.ws.iface.StaffNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffNotificationServiceImpl implements StaffNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private final ModerationRepository textModerationRepository;

    private final PhotoDescriptionModerationRepository descriptionModerationRepository;

    private final UserPhotoRepository photoRepository;

    private final UserRepository userRepository;

    private final VideoAnswerRepository videoAnswerRepository;

    private static final String PENDING_TEXTS_CNT = "/notificationTopic/moderation/pendingTextsCnt";

    private static final String PENDING_DESCRIPTION_CNT = "/notificationTopic/moderation/pendingDescriptionCnt";

    private static final String PENDING_PHOTOS_CNT = "/notificationTopic/moderation/pendingPhotosCnt";

    private static final String PENDING_VIDEOS_CNT = "/notificationTopic/moderation/pendingVideosCnt";

    private static final String VERIFICATION_PHOTOS_CNT = "/notificationTopic/moderation/pendingVerificationPhotosCnt";

    @Override
    public void sendNewPendingTextsCnt() {

        int count = textModerationRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        PendingTextsCountPayload payload = new PendingTextsCountPayload().setCount(count);

        log.debug("Отправка нового количества ожидающих модерации текстов: {}", count);
        messagingTemplate.convertAndSend(PENDING_TEXTS_CNT, payload);
    }

    @Override
    public void sendNewPendingDescriptionCnt() {

        int count = descriptionModerationRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        PendingDescriptionCountPayload payload = new PendingDescriptionCountPayload().setCount(count);

        log.debug("Отправка нового количества ожидающих модерации описаний фото: {}", count);
        messagingTemplate.convertAndSend(PENDING_DESCRIPTION_CNT, payload);
    }

    @Override
    public void sendNewPendingPhotosCnt() {

        int count = photoRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        PendingPhotosCountPayload payload = new PendingPhotosCountPayload().setCount(count);

        log.debug("Отправка нового количества ожидающих модерации фото: {}", count);
        messagingTemplate.convertAndSend(PENDING_PHOTOS_CNT, payload);
    }

    @Override
    public void sendNewPendingVideosCnt() {

        int count = videoAnswerRepository.countByFinalStatusAndLockedByIsNull(FinalModerationStatus.PENDING);
        PendingVideosCountPayload payload = new PendingVideosCountPayload().setCount(count);

        log.debug("Отправка нового количества ожидающих модерации видео: {}", count);
        messagingTemplate.convertAndSend(PENDING_VIDEOS_CNT, payload);
    }

    @Override
    public void sendNewVerificationPhotoEvent() {

        int count = userRepository.countPendingVerificationPhotosCnt();

        log.debug("Отправка нового количества ожидающих модерации фото для верификации: {}", count);
        messagingTemplate.convertAndSend(VERIFICATION_PHOTOS_CNT, count);
    }
}