package com.spandev.dating.ws.impl;

import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.ws.iface.TextModeratedNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class TextModeratedNotificationServiceImpl implements TextModeratedNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private static final String FIELD_MODERATION_STATS = "/notificationTopic/user/%s/fieldModerationStats";

    @Override
    public void sendNewStats(User user, FieldModerationStatsDto dto) {

        String topic = String.format(FIELD_MODERATION_STATS, user.getUuidId());
        messagingTemplate.convertAndSend(topic, dto);
    }
}
