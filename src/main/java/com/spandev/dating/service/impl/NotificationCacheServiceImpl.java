package com.spandev.dating.service.impl;

import com.spandev.dating.dto.notifications.StaffMessagesDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.NotificationRepository;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.service.iface.NotificationCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationCacheServiceImpl implements NotificationCacheService {

    private final TicketMessageRepository messageRepository;

    private final NotificationRepository notificationRepository;

    @Override
    @Cacheable(value = "ticketMessagesCnt", key = "{#currentUser.UuidId}")
    public int getTicketMessagesCnt(User currentUser) {

        log.info("Cache miss. About to fetch new messages count from DB for UUID {}",
                currentUser.getUuidId());
        return getNewMessagesFromDB(currentUser);
    }

    @Override
    @Cacheable(value = "notificationsCnt", key = "{#currentUser.UuidId}")
    public int getNotificationsCnt(User currentUser) {

        log.info("Cache miss. About to fetch new notifications count from DB for UUID {}",
                currentUser.getUuidId());
        return getNewNotificationsFromDB(currentUser);
    }

    @Override
    @Transactional(readOnly = true)
    public StaffMessagesDto getDataFromDB(User currentUser) {

        int newMessagesCnt = getNewMessagesFromDB(currentUser);
        int newNotifications = getNewNotificationsFromDB(currentUser);

        return new StaffMessagesDto()
                .setNewNotificationsCnt(newNotifications)
                .setNewMessagesCnt(newMessagesCnt);
    }

    private int getNewMessagesFromDB(User currentUser) {

        return messageRepository.findUnreadMessagesCntByTicketAuthor(currentUser.getUuidId());
    }

    private int getNewNotificationsFromDB(User currentUser) {

        return notificationRepository.findUnreadNotificationsCntByRecipientUuid(currentUser.getUuidId());
    }
}
