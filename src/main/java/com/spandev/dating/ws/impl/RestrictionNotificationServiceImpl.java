package com.spandev.dating.ws.impl;

import com.spandev.dating.events.BlockUserEvent;
import com.spandev.dating.events.UnblockUserEvent;
import com.spandev.dating.events.UserRestrictionEvent;
import com.spandev.dating.ws.iface.RestrictionNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RestrictionNotificationServiceImpl implements RestrictionNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private static final String RESTRICTION_EVENT = "/notificationTopic/user/%s/restriction";

    @Override
    public void sendNewRestrictionEvent(UserRestrictionEvent event) {

        log.info("Sending event: {}, user: {}", event.getOperation().toString(), event.getUserUuid());
        String topic = String.format(RESTRICTION_EVENT, event.getUserUuid());
        messagingTemplate.convertAndSend(topic, event);
    }

    @Override
    public void sendUnblockUserEvent(UnblockUserEvent event) {

        log.info("Sending unblock user event. Unblocked UUID: {}", event.getRecipientUuid());
        String topic = String.format(RESTRICTION_EVENT, event.getRecipientUuid());
        messagingTemplate.convertAndSend(topic, event);
    }

    @Override
    public void sendBlockUserEvent(BlockUserEvent event) {

        log.info("Sending block user event. Blocked UUID: {}", event.getRecipientUuid());
        String topic = String.format(RESTRICTION_EVENT, event.getRecipientUuid());
        messagingTemplate.convertAndSend(topic, event);
    }
}
