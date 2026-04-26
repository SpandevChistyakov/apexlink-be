package com.spandev.dating.ws.iface;

import com.spandev.dating.dto.like.LikeRequestDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.service.kafka.dto.KafkaChatMessage;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;

import java.util.UUID;

public interface WebSocketNotificationService {

    void sendProfileViewNotification(ViewProfileNotificationDto viewProfileDto);

    void sendNewLikeNotification(LikeRequestDto requestDto);

    void sendNewMessageNotification(KafkaChatMessage messageData);

    void broadcastToAll(String message);

    void sendToUser(UUID userUuid, Object payload);
}
