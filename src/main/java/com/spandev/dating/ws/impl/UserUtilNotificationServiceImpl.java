package com.spandev.dating.ws.impl;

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

    private static final String GREETING_VIDEO_MODERATION_STATUS = "/notificationTopic/user/%s/greetingVideoModerationStatus";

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
}
