package com.spandev.dating.service.iface;

import com.spandev.dating.dto.DataContainer;
import com.spandev.dating.dto.NotificationDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.NotificationType;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    DataContainer<NotificationDto> getUserNotifications(User currentUser, Pageable pageable);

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
