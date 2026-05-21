package com.spandev.dating.ws.iface;

import com.spandev.dating.events.VideoModeratedEvent;

import java.util.UUID;

public interface UserUtilNotificationService {

    void sendVerifiedStatus(UUID userUuid, Boolean verified);

    void sendVideoModerationResult(VideoModeratedEvent event);
}
