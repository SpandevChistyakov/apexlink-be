package com.spandev.dating.service.impl;

import com.spandev.dating.dto.DataContainer;
import com.spandev.dating.dto.NotificationDto;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.entity.Notification;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.events.UserNotificationEvent;
import com.spandev.dating.exception.common.EntityNotFoundException;
import com.spandev.dating.mapper.NotificationMapper;
import com.spandev.dating.repository.NotificationRepository;
import com.spandev.dating.service.iface.NotificationService;
import com.spandev.dating.service.iface.UserCacheService;
import com.spandev.dating.service.util.BlockDataMapper;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;

    private final NotificationMapper mapper;

    private final BlockDataMapper blockDataMapper;

    private final UserCacheService cacheService;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(readOnly = true)
    public DataContainer<NotificationDto> getUserNotifications(User currentUser, Pageable pageable) {

        log.debug("""
                
                About to get notification page.
                Page number: {},
                Page size: {}
                """, pageable.getPageNumber(), pageable.getPageSize());

        Page<Notification> notifications = notificationRepository.findAllByRecipientUuidId(currentUser.getUuidId(), pageable);
        List<NotificationDto> dtoList = mapToDtoList(notifications.getContent());

        return new DataContainer<NotificationDto>()
                .setItems(dtoList)
                .setTotalElements(notifications.getTotalElements())
                .setTotalPages(notifications.getTotalPages());
    }

    @Override
    @Transactional
    public void saveNewNotification(
            User recipient,
            NotificationType type,
            Integer blockReason,
            String blockedContent,
            String moderatorComment
    ) {

        log.debug("About to save new Notification");
        Instant now = Instant.now();

        notificationRepository.save(
                new Notification()
                        .setRecipient(recipient)
                        .setType(type)
                        .setBlockReason(blockReason)
                        .setBlockedContent(blockedContent)
                        .setModeratorComment(moderatorComment)
                        .setCreatedAt(now)
        );

        log.info("""
                
                Notification saved.
                Recipient: {},
                Type: {},
                Saved at: {}
                """, recipient.getUuidId(), type.getName(), now);
    }

    @Override
    @Transactional
    public ServerResponse<Void> setAllRead(User currentUser) {

        log.debug("About to set all notifications of user {} checked", currentUser.getUuidId());
        notificationRepository.setAllReadByUser(currentUser.getUuidId());

        cacheService.evictNotificationsCntCache(currentUser.getUuidId());
        eventPublisher.publishEvent(
                new UserNotificationEvent()
                        .setRecipientUuid(currentUser.getUuidId())
        );

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional
    public void setNotificationChecked(Long notificationId, User currentUser) {

        int updated = notificationRepository.markAsRead(notificationId, currentUser.getId());
        if (updated == 0) {

            log.warn("Notification not found. ID: {}", notificationId);
            throw new EntityNotFoundException("Notification not found");
        }

        cacheService.evictNotificationsCntCache(currentUser.getUuidId());
        eventPublisher.publishEvent(
                new UserNotificationEvent()
                        .setRecipientUuid(currentUser.getUuidId())
        );
    }

    private List<NotificationDto> mapToDtoList(List<Notification> notificationsList) {

        log.debug("About to create notificationDto list of {} items", notificationsList.size());

        List<NotificationDto> res = new ArrayList<>();
        for (Notification notification : notificationsList) {

            NotificationDto dto = mapper.toDto(notification);
            String reason = blockDataMapper.getBlockReasonDescription(
                    notification.getType(),
                    notification.getBlockReason()
            );
            dto
                    .setHeader(notification.getType().getName())
                    .setReason(reason);

            res.add(dto);
        }

        log.debug("The list successfully built");
        return res;
    }
}
