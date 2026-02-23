package com.spandev.dating.service.impl;

import com.spandev.dating.entity.User;
import com.spandev.dating.service.iface.ProfileViewService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.iface.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

import static com.spandev.dating.constant.Constants.OFFLINE;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketNotificationServiceImpl implements WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private final UserService userService;

    private final ProfileViewService viewService;

    /**
     * Отправить уведомление о просмотре профиля
     */
    @Override
    public void sendProfileViewNotification(User profileOwner, User viewer) {

        UUID profileOwnerUuid = null;

        try {
            viewService.saveProfileView(profileOwner, viewer);
            profileOwnerUuid = profileOwner.getUuidId();
            String userOnlineStatus = userService.getLastActive(profileOwnerUuid);
            if (!userOnlineStatus.equals(OFFLINE)) {

                // Отправляем в личный канал пользователя
                // /topic/user/{userId}/notifications - личная очередь уведомлений
                Integer uncheckedViewCnt = viewService.getUncheckedViewCnt(profileOwnerUuid);
                messagingTemplate.convertAndSend("/notificationTopic/user/" + profileOwnerUuid + "/notifications", uncheckedViewCnt);

                log.info("Sent profile view notification to user {} from user {}",
                        profileOwnerUuid, viewer.getId());
            }
        } catch (Exception e) {
            log.error("Failed to send notification to user {}: {}", profileOwnerUuid, e.getMessage());
        }
    }

    /**
     * Отправить массовое уведомление (если нужно всем онлайн)
     */
    public void broadcastToAll(String message) {

        messagingTemplate.convertAndSend("/notificationTopic/broadcast", message);
    }

    /**
     * Отправить конкретному пользователю
     */
    public void sendToUser(UUID userUuid, Object payload) {

        messagingTemplate.convertAndSend("/notificationTopic/user/" + userUuid, payload);
    }

}
