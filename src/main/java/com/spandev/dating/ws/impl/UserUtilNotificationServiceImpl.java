package com.spandev.dating.ws.impl;

import com.spandev.dating.dto.user.VerificationStatusDto;
import com.spandev.dating.events.UpdatePhotoVerificationStatusEvent;
import com.spandev.dating.events.UserContentOperationEvent;
import com.spandev.dating.events.UserVerifiedEvent;
import com.spandev.dating.events.VideoModeratedEvent;
import com.spandev.dating.ws.iface.UserUtilNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserUtilNotificationServiceImpl implements UserUtilNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private static final String VERIFIED_STATUS = "/notificationTopic/user/%s/verifiedStatus";

    private static final String CONTENT_OPERATION = "/notificationTopic/user/%s/contentOperation";

    private static final String GREETING_VIDEO_MODERATION_STATUS = "/notificationTopic/user/%s/greetingVideoModerationStatus";

    private static final String VERIFICATION_PHOTO_STATUS = "/notificationTopic/user/%s/verificationPhotoStatus";

    private static final String VERIFICATION_DATA = "/notificationTopic/user/%s/verificationData";

    @Override
    public void sendVerifiedStatus(UUID userUuid, Boolean verified) {

        String topic = String.format(VERIFIED_STATUS, userUuid);
        messagingTemplate.convertAndSend(topic, verified);
    }

    @Override
    public void sendVideoModerationResult(VideoModeratedEvent event) {

        String topic = String.format(GREETING_VIDEO_MODERATION_STATUS, event.getUserUuid());
        messagingTemplate.convertAndSend(topic, event.getFinalStatus().getId());
    }

    @Override
    public void sendUserVerifiedEvent(UserVerifiedEvent event) {

        String topic = String.format(VERIFIED_STATUS, event.getUuid());
        messagingTemplate.convertAndSend(topic, event);
    }

    @Override
    public void sendUserContentOperation(UserContentOperationEvent event) {

        String topic = String.format(CONTENT_OPERATION, event.getRecipientUuid());
        messagingTemplate.convertAndSend(topic, event);
    }

    @Override
    public void sendUpdatePhotoVerificationStatusEvent(UpdatePhotoVerificationStatusEvent event) {

        String topic = String.format(VERIFICATION_PHOTO_STATUS, event.getUuid());
        messagingTemplate.convertAndSend(topic, event);
    }

    @Override
    public void sendUpdateVerificationDataEvent(VerificationStatusDto dto) {

        String topic = String.format(VERIFICATION_DATA, dto.getRecipientUuid());
        messagingTemplate.convertAndSend(topic, dto);
    }
}
