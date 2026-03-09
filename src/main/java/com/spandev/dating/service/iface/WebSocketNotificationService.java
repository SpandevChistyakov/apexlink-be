package com.spandev.dating.service.iface;

import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;

public interface WebSocketNotificationService {

    void sendProfileViewNotification(ViewProfileNotificationDto viewProfileDto);
}
