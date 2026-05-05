package com.spandev.dating.ws.iface;

import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.entity.User;

public interface TextModeratedNotificationService {

    void sendNewStats(User user, FieldModerationStatsDto dto);
}
