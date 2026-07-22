package com.spandev.dating.ws.iface;

import com.spandev.dating.events.UserNotificationEvent;
import com.spandev.dating.service.kafka.dto.KafkaChatMessage;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;

public interface WebSocketNotificationService {

    void sendProfileViewNotification(ViewProfileNotificationDto viewProfileDto);

    void sendNewMessageNotification(KafkaChatMessage messageData);

    void sendNewUserNotification(UserNotificationEvent event);

    void broadcastToAll(String message);
}
