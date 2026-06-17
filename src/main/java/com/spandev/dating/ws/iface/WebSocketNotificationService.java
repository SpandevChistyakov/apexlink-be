package com.spandev.dating.ws.iface;

import com.spandev.dating.service.kafka.dto.KafkaChatMessage;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;

public interface WebSocketNotificationService {

    void sendProfileViewNotification(ViewProfileNotificationDto viewProfileDto);

    void sendNewMessageNotification(KafkaChatMessage messageData);

    void broadcastToAll(String message);
}
