package com.spandev.dating.ws.impl;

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

    @Override
    public void sendVerifiedStatus(UUID userUuid, Boolean verified) {

        String topic = String.format(VERIFIED_STATUS, userUuid);
        messagingTemplate.convertAndSend(topic, verified);
    }
}
