package com.spandev.dating.adminService.util;

import com.spandev.dating.dto.moderation.PendingItemDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.NotificationType;
import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.events.UserNotificationEvent;
import com.spandev.dating.service.iface.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import static com.spandev.dating.constant.Constants.REJECT;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceUtil {

    private final ApplicationEventPublisher eventPublisher;

    private final NotificationService notificationService;

    public FinalModerationStatus getFinalStatus(AiModerationVerdict verdict) {

        // CLEAN -> APPROVED
        // REJECTED -> REJECTED
        // SUSPICIOUS -> PENDING
        return switch (verdict) {
            case CLEAN -> FinalModerationStatus.APPROVED;
            case REJECTED -> FinalModerationStatus.REJECTED;
            case SUSPICIOUS -> FinalModerationStatus.PENDING;
        };
    }

    public void handleNotification(PendingItemDto itemDto, User user, NotificationType notificationType) {

        if (REJECT.equals(itemDto.getDecision())) {

            saveNewNotification(itemDto, user, notificationType);
            publishVideoRejectedEvent(user);
        }
    }

    private void saveNewNotification(PendingItemDto request, User user, NotificationType notificationType) {

        log.debug("About to save notification. Text rejected. Owner: {}", user.getUuidId());
        notificationService.saveNewNotification(
                user,
                notificationType,
                request.getBlockReason().getId(),
                request.getContent(),
                request.getStaffComment()
        );
    }

    private void publishVideoRejectedEvent(User user) {

        log.debug("About to publish event. Text rejected. Owner: {}", user.getUuidId());
        UserNotificationEvent event = new UserNotificationEvent().setRecipientUuid(user.getUuidId());
        eventPublisher.publishEvent(event);
    }
}
