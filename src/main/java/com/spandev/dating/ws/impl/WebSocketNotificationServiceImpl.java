package com.spandev.dating.ws.impl;

import com.spandev.dating.dto.messages.AnsweredMessageDto;
import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.dto.messages.ReactionDto;
import com.spandev.dating.dto.messages.WSMessageDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.*;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.FavoriteRepository;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.repository.NotificationRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.ProfileViewService;
import com.spandev.dating.service.iface.UrlProviderService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.kafka.dto.KafkaChatMessage;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import com.spandev.dating.service.util.MessageUtilService;
import com.spandev.dating.service.util.UserUtil;
import com.spandev.dating.ws.iface.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static com.spandev.dating.constant.Constants.OFFLINE;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketNotificationServiceImpl implements WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private final UserService userService;

    private final UserRepository userRepository;

    private final ProfileViewService viewService;

    private final MessageRepository messageRepository;

    private final MessageUtilService messageUtilService;

    private final NotificationRepository notificationRepository;

    private final UserUtil userUtil;

    private final FavoriteRepository favoriteRepository;

    private final UrlProviderService urlProviderService;

    private static final String MESSAGE_TOPIC = "/notificationTopic/user/%s/message";

    private static final String NEW_VIEW_TOPIC = "/notificationTopic/user/%s/newView";

    private static final String NOTIFICATION_TOPIC = "/notificationTopic/user/%s/newNotificationCnt";

    private static final String BROADCAST_TOPIC = "/notificationTopic/broadcast";

    @Override
    public void sendNewMessageNotification(KafkaChatMessage messageData) {

        UUID initiatorUuid = messageData.getInitiator();
        UUID recipientUuid = messageData.getRecipient();
        int recipientMsgCnt = getUncheckedMsgCnt(recipientUuid);

        AnsweredMessageDto answeredMessage = messageUtilService.getAnsweredMessageData(messageData.getAnswerTo());

        notifyRecipient(recipientUuid, initiatorUuid, messageData, recipientMsgCnt, answeredMessage);
        notifyInitiator(initiatorUuid, recipientUuid, messageData, answeredMessage);
    }

    @Override
    public void sendNewUserNotification(UserNotificationEvent event) {

        UUID recipientUuid = event.getRecipientUuid();
        String userOnlineStatus = userService.getLastActive(recipientUuid);

        if (OFFLINE.equals(userOnlineStatus)) {

            return;
        }

        int unreadNotificationsCnt = notificationRepository.findUnreadNotificationsCntByRecipientUuid(recipientUuid);
        String topic = String.format(NOTIFICATION_TOPIC, recipientUuid);
        messagingTemplate.convertAndSend(topic, unreadNotificationsCnt);

        log.info("Notification sent for user {}", recipientUuid);
    }

    private void notifyInitiator(
            UUID initiatorUuid,
            UUID recipientUuid,
            KafkaChatMessage messageData,
            AnsweredMessageDto answeredMessage
    ) {

//        String userOnlineStatus = userService.getLastActive(initiatorUuid);
//        if (OFFLINE.equals(userOnlineStatus)) {
//            return;
//        }

        String topic = String.format(MESSAGE_TOPIC, initiatorUuid);

        WSMessageDto messageDto = new WSMessageDto()
                .setChatId(recipientUuid)
                .setClientMessageId(messageData.getClientMessageId())
                .setCreatedAt(messageData.getCreatedAt())
                .setAnsweredMessage(answeredMessage)
                .setDelivered(true);
        messagingTemplate.convertAndSend(topic, messageDto);

        log.info("Уведомление об успешной доставке отправлено пользователю {}", initiatorUuid);
    }

    private void notifyRecipient(
            UUID recipientUuid,
            UUID initiatorUuid,
            KafkaChatMessage messageData,
            int unreadMsgCnt,
            AnsweredMessageDto answeredMessage) {

//        String userOnlineStatus = userService.getLastActive(recipientUuid);
//        if (OFFLINE.equals(userOnlineStatus)) {
//            return;
//        }

        String topic = String.format(MESSAGE_TOPIC, recipientUuid);
        int chatMsgCnt = messageRepository.findChatMsgCnt(recipientUuid, initiatorUuid);

        WSMessageDto messageDto = new WSMessageDto()
                .setChatId(initiatorUuid)
                .setContent(messageData.getContent())
                .setTotalMsgCnt(unreadMsgCnt)
                .setClientMessageId(messageData.getClientMessageId())
                .setCreatedAt(messageData.getCreatedAt())
                .setAnsweredMessage(answeredMessage)
                .setChatMsgCnt(chatMsgCnt);
        messagingTemplate.convertAndSend(topic, messageDto);

        boolean isFavorite = favoriteRepository.isUserInFavorites(recipientUuid, initiatorUuid);
        User recipient = userRepository.findByUuidId(initiatorUuid).orElseThrow(UserNotFoundException::new);
        ChatPreview preview = new ChatPreview()
                .setChatId(initiatorUuid)
                .setUnreadCnt(chatMsgCnt)
                .setType("previewData")
                .setRecipient(
                        new ChatPreview.Recipient()
                                .setName(recipient.getName())
                                .setUuid(recipient.getUuidId())
                                .setGender(recipient.getGender().getId())
                                .setFavorite(isFavorite)
                                .setAge(userUtil.getFullYears(recipient.getBirthDate()))
                                .setAvatarUrl(urlProviderService.getThumbnailLink(recipient.getUuidId()))
                                .setLastActive(userService.getLastActive(recipient.getUuidId()))
                )
                .setLastMessage(
                        new ChatPreview.LastMessage()
                                .setContent(messageData.getContent())
                                .setClientMessageId(messageData.getClientMessageId())
                                .setCreatedAt(messageData.getCreatedAt())
                                .setChecked(false)
                                .setMine(false)
                );
        messagingTemplate.convertAndSend(topic, preview);

        log.info("New message notification sent for user {}", recipientUuid);
    }

    @Transactional(readOnly = true)
    public int getUncheckedMsgCnt(UUID uuid) {

        return messageRepository.countUncheckedByUserUuid(uuid);
    }

    @Override
    public void sendProfileViewNotification(ViewProfileNotificationDto viewProfileDto) {

        UUID profileOwnerUuid = viewProfileDto.getProfileOwnerUuid();

        try {
            boolean notificationRequired = viewService.saveProfileView(viewProfileDto);
            if (!notificationRequired) {
                return;
            }

            String userOnlineStatus = userService.getLastActive(profileOwnerUuid);
            if (OFFLINE.equals(userOnlineStatus)) {
                return;
            }

            Integer uncheckedViewCnt = viewService.getUncheckedViewCnt(viewProfileDto.getProfileOwnerId());
            String topic = String.format(NEW_VIEW_TOPIC, profileOwnerUuid);
            messagingTemplate.convertAndSend(topic, uncheckedViewCnt);

            log.info("Уведомление о просмотре отправлено. Гость: {}, владелец профиля: {}",
                    viewProfileDto.getViewerUuid(), profileOwnerUuid);

        } catch (Exception e) {
            log.error("Не удалось отправить уведомление пользователю {}: {}", profileOwnerUuid, e.getMessage(), e);
        }
    }

    @Override
    public void sendChatReadNotification(ChatMessagesReadEvent event) {

        String userOnlineStatus = userService.getLastActive(event.getRecipient());
        if (OFFLINE.equals(userOnlineStatus)) {
            return;
        }

        log.info("""
                        
                        Sending chat read notification.
                        ChatId: {},
                        RecipientId: {},
                        Type: {}
                        """,
                event.getChatId(),
                event.getRecipient(),
                event.getType());

        String topic = String.format(MESSAGE_TOPIC, event.getRecipient());
        messagingTemplate.convertAndSend(topic, event);
    }

    @Override
    public void sendMessageReactionNotification(ReactionDto reactionDto) {

        String reactionAuthor = userService.getLastActive(reactionDto.getUserUuid());
        if (!OFFLINE.equals(reactionAuthor)) {

            String topic = String.format(MESSAGE_TOPIC, reactionDto.getUserUuid());
            messagingTemplate.convertAndSend(topic, reactionDto);
            log.debug("""
                    
                    Websocket notification sent
                    Topic: {}
                    """, topic);
        }

        String reactionRecipient = userService.getLastActive(reactionDto.getChatId());
        if (!OFFLINE.equals(reactionRecipient)) {

            String topic = String.format(MESSAGE_TOPIC, reactionDto.getChatId());
            messagingTemplate.convertAndSend(topic, reactionDto);
            log.debug("""
                    
                    Websocket notification sent
                    Topic: {}
                    """, topic);
        }
    }

    @Override
    public void sendEditMessageNotification(EditMessageEvent event) {

        String recipientOnlineStatus = userService.getLastActive(event.getRecipientUuid());
        if (!OFFLINE.equals(recipientOnlineStatus)) {

            String topic = String.format(MESSAGE_TOPIC, event.getRecipientUuid());
            messagingTemplate.convertAndSend(topic, event);
        }
    }

    @Override
    public void sendDeleteMessageNotification(DeleteMessageEvent event) {

        String recipientOnlineStatus = userService.getLastActive(event.getRecipientUuid());
        if (!OFFLINE.equals(recipientOnlineStatus)) {

            String topic = String.format(MESSAGE_TOPIC, event.getRecipientUuid());
            messagingTemplate.convertAndSend(topic, event);
        }
    }

    @Override
    public void sendClearChatNotification(ClearChatEvent event) {

        String topic = String.format(MESSAGE_TOPIC, event.getRecipientUuid());
        messagingTemplate.convertAndSend(topic, event);
    }

    /**
     * Отправить массовое уведомление (если нужно всем онлайн)
     */
    @Override
    public void broadcastToAll(String message) {

        messagingTemplate.convertAndSend(BROADCAST_TOPIC, message);
    }
}