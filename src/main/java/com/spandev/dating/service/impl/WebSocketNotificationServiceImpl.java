package com.spandev.dating.service.impl;

import com.spandev.dating.service.iface.ProfileViewService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.iface.WebSocketNotificationService;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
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

    @Override
    public void sendProfileViewNotification(ViewProfileNotificationDto viewProfileDto) {

        UUID profileOwnerUuid = null;

        try {
            boolean notificationRequired = viewService.saveProfileView(viewProfileDto);
            if (notificationRequired) {

                profileOwnerUuid = viewProfileDto.getProfileOwnerUuid();
                String userOnlineStatus = userService.getLastActive(profileOwnerUuid);
                if (!userOnlineStatus.equals(OFFLINE)) {

                    // Отправляем в личный канал пользователя
                    // /topic/user/{userId}/notifications - личная очередь уведомлений
                    Integer uncheckedViewCnt = viewService.getUncheckedViewCnt(viewProfileDto.getProfileOwnerId());
                    messagingTemplate.convertAndSend("/notificationTopic/user/" + profileOwnerUuid + "/notifications", uncheckedViewCnt);

                    log.info("Уведомление о просмотре отправлено. Гость: {}, владелец профиля: {}", viewProfileDto.getViewerUuid(), profileOwnerUuid);
                }
            }
        } catch (Exception e) {
            log.error("Не удалось отправить уведомление пользователю {}: {}", profileOwnerUuid, e.getMessage());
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
