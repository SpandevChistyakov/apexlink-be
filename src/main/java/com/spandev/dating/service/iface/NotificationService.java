package com.spandev.dating.service.iface;

import com.spandev.dating.dto.NotificationDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.NotificationType;

import java.util.List;

public interface NotificationService {

    ServerResponse<List<NotificationDto>> getUserNotifications(User currentUser);

    void saveNewNotification(
            User recipient,
            NotificationType type,
            Integer blockReason,
            String blockedContent,
            String moderatorComment
    );

    ServerResponse<Void> setAllRead(User currentUser);

    void setNotificationChecked(Long notificationId, User currentUser);
}
