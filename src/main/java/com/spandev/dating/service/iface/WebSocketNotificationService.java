package com.spandev.dating.service.iface;

import com.spandev.dating.entity.User;

import java.util.UUID;

public interface WebSocketNotificationService {

    void sendProfileViewNotification(User profileOwner, User viewer);
}
