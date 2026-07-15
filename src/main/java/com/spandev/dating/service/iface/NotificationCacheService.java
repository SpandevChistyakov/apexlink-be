package com.spandev.dating.service.iface;

import com.spandev.dating.dto.notifications.StaffMessagesDto;
import com.spandev.dating.entity.User;

public interface NotificationCacheService {

    int getTicketMessagesCnt(User currentUser);

    int getNotificationsCnt(User currentUser);

    StaffMessagesDto getDataFromDB(User currentUser);
}
