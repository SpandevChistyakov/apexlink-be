package com.spandev.dating.ws.impl;

import com.spandev.dating.dto.like.LikeRequestDto;
import com.spandev.dating.dto.like.WSLikeStatsDto;
import com.spandev.dating.dto.like.WSMutualLikeDto;
import com.spandev.dating.dto.messages.WSMessageDto;
import com.spandev.dating.entity.Likes;
import com.spandev.dating.entity.MutualLikes;
import com.spandev.dating.entity.User;
import com.spandev.dating.repository.LikeRepository;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.repository.MutualLikesRepository;
import com.spandev.dating.service.iface.ProfileViewService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.kafka.dto.KafkaChatMessage;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.ws.iface.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.OFFLINE;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebSocketNotificationServiceImpl implements WebSocketNotificationService {

    private final SimpMessagingTemplate messagingTemplate;

    private final UserService userService;

    private final ProfileViewService viewService;

    private final LikeRepository likeRepository;

    private final MutualLikesRepository mutualLikesRepository;

    private final CacheUtil cacheUtil;

    private final MessageRepository messageRepository;

    private static final String MESSAGE_TOPIC = "/notificationTopic/user/%s/newMessage";

    private static final String NOTIFICATION_TOPIC = "/notificationTopic/user/%s/newView";

    private static final String LIKES_TOPIC = "/notificationTopic/user/%s/likes";

    private static final String MUTUAL_LIKE_TOPIC = "/notificationTopic/user/%s/mutualLike";

    private static final String BROADCAST_TOPIC = "/notificationTopic/broadcast";

    private static final String USER_TOPIC = "/notificationTopic/user/%s";

    @Override
    public void sendNewMessageNotification(KafkaChatMessage messageData) {

        UUID initiatorUuid = messageData.getInitiator();
        UUID recipientUuid = messageData.getRecipient();
        int recipientMsgCnt = getUncheckedMsgCnt(recipientUuid);

        notifyRecipient(recipientUuid, initiatorUuid, messageData.getContent(), recipientMsgCnt);
        notifyInitiator(initiatorUuid, recipientUuid);
    }

    private void notifyInitiator(UUID initiatorUuid, UUID recipientUuid) {

        String userOnlineStatus = userService.getLastActive(initiatorUuid);
        if (OFFLINE.equals(userOnlineStatus)) {
            return;
        }

        String topic = String.format(MESSAGE_TOPIC, initiatorUuid);

        WSMessageDto messageDto = new WSMessageDto()
                .setChatId(recipientUuid)
                .setDelivered(true);
        messagingTemplate.convertAndSend(topic, messageDto);

        log.info("Уведомление об успешной доставке отправлено пользователю {}", initiatorUuid);
    }

    private void notifyRecipient(UUID recipientUuid, UUID initiatorUuid, String content, int unreadMsgCnt) {

        String userOnlineStatus = userService.getLastActive(recipientUuid);
        if (OFFLINE.equals(userOnlineStatus)) {
            return;
        }

        String topic = String.format(MESSAGE_TOPIC, recipientUuid);
        int chatMsgCnt = messageRepository.findChatMsgCnt(recipientUuid, initiatorUuid);

        WSMessageDto messageDto = new WSMessageDto()
                .setChatId(initiatorUuid)
                .setContent(content)
                .setTotalMsgCnt(unreadMsgCnt)
                .setChatMsgCnt(chatMsgCnt);
        messagingTemplate.convertAndSend(topic, messageDto);

        log.info("Уведомление о новом сообщении отправлено пользователю {}", recipientUuid);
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
            String topic = String.format(NOTIFICATION_TOPIC, profileOwnerUuid);
            messagingTemplate.convertAndSend(topic, uncheckedViewCnt);

            log.info("Уведомление о просмотре отправлено. Гость: {}, владелец профиля: {}",
                    viewProfileDto.getViewerUuid(), profileOwnerUuid);

        } catch (Exception e) {
            log.error("Не удалось отправить уведомление пользователю {}: {}", profileOwnerUuid, e.getMessage(), e);
        }
    }

    @Override
    public void sendNewLikeNotification(LikeRequestDto requestDto) {

        try {
            UUID fromUserUuid = requestDto.getFromUserUuid();
            UUID toUserUuid = requestDto.getToUserUuid();

            // Получаем данные для обоих пользователей одним запросом
            List<UUID> uuids = List.of(fromUserUuid, toUserUuid);
            List<Likes> likesList = likeRepository.findAllByUserUuids(uuids);
            List<MutualLikes> mutualLikes = mutualLikesRepository.findAllByUserUuids(uuids);

            MutualLikes mutualLike = isMutual(mutualLikes, fromUserUuid, toUserUuid);
            if (mutualLike != null) {

                WSMutualLikeDto mutualLikeDto = new WSMutualLikeDto()
                        .setFromUser(fromUserUuid)
                        .setToUser(toUserUuid);
                sendMutualLikeNotification(mutualLikeDto);
            }

            // Отправляем уведомления обоим
            sendLikeNotificationToUser(fromUserUuid, likesList, mutualLikes);
            sendLikeNotificationToUser(toUserUuid, likesList, mutualLikes);

            log.info("Уведомления о лайках отправлены пользователям {} и {}", fromUserUuid, toUserUuid);

        } catch (Exception e) {
            log.error("Ошибка при отправке уведомлений о лайках: {}", e.getMessage(), e);
        }
    }

    /**
     * Метод выясняет породил ли Like взаимность. В случае взаимного лайка отправляется уведомление обоим.
     * fromUser на фронте получает модалку "Симпатия взаимна". toUser, если в данный момент находится на
     * странице fromUser, наблюдает преобразование Like в MutualLike (сердечко на фото профиля)
     *
     * @param mutualLikes  - список всех взаимных лайков, где одной из сторон является fromUser или toUser
     * @param fromUserUuid - UUID пользователя, кликнувшего по сердечку
     * @param toUserUuid   - UUID пользователя, в профиле которого находится fromUser
     * @return MutualLikes, где сторонами являются fromUser И toUser
     */
    private MutualLikes isMutual(List<MutualLikes> mutualLikes, UUID fromUserUuid, UUID toUserUuid) {

        for (MutualLikes like : mutualLikes) {

            User firstUser = like.getFirstUser();
            User secondUser = like.getSecondUser();

            if ((firstUser.getUuidId().equals(fromUserUuid) && secondUser.getUuidId().equals(toUserUuid)) ||
                    (firstUser.getUuidId().equals(toUserUuid) && secondUser.getUuidId().equals(fromUserUuid))) {
                return like;
            }
        }

        return null;
    }

    /**
     * Универсальный метод для отправки уведомления конкретному пользователю
     */
    private void sendLikeNotificationToUser(UUID userUuid, List<Likes> likesList, List<MutualLikes> mutualLikes) {

        WSLikeStatsDto notification = buildUserNotification(userUuid, likesList, mutualLikes);
        String topic = String.format(LIKES_TOPIC, userUuid);
        messagingTemplate.convertAndSend(topic, notification);
    }

    private void sendMutualLikeNotification(WSMutualLikeDto mutualLikeDto) {

        String fromUserTopic = String.format(MUTUAL_LIKE_TOPIC, mutualLikeDto.getFromUser());
        String toUserTopic = String.format(MUTUAL_LIKE_TOPIC, mutualLikeDto.getToUser());

        log.info("Отправляю уведомление о взаимном лайке пользователям {}, {}",
                mutualLikeDto.getFromUser(), mutualLikeDto.getToUser());
        messagingTemplate.convertAndSend(fromUserTopic, mutualLikeDto);
        messagingTemplate.convertAndSend(toUserTopic, mutualLikeDto);
    }

    /**
     * Собирает статистику лайков для конкретного пользователя
     */
    private WSLikeStatsDto buildUserNotification(UUID userUuid, List<Likes> likesList, List<MutualLikes> mutualLikes) {

        // Подсчет лайков
        Map<String, Integer> userLikeStatsMap = getUserLikeStatsMap(userUuid, likesList);

        // Подсчет мэтчей
        int newMutualLikes = 0;
        int totalMutualLikes = 0;

        for (MutualLikes ml : mutualLikes) {
            if (ml.getFirstUser().getUuidId().equals(userUuid)) {
                if (!ml.isFirstChecked()) {
                    newMutualLikes++;
                }
                totalMutualLikes++;
            } else if (ml.getSecondUser().getUuidId().equals(userUuid)) {
                if (!ml.isSecondChecked()) {
                    newMutualLikes++;
                }
                totalMutualLikes++;
            }
        }

        WSLikeStatsDto stats = new WSLikeStatsDto()
                .setTotalLikes(userLikeStatsMap.get("totalLikes"))
                .setNewLikes(userLikeStatsMap.get("newLikes"))
                .setTotalMutualLikes(totalMutualLikes)
                .setNewMutualLikes(newMutualLikes)
                .setILike(userLikeStatsMap.get("iLike"));

        cacheUtil.saveUserStatsToRedis(userUuid, stats);

        return stats;
    }

    private Map<String, Integer> getUserLikeStatsMap(UUID userUuid, List<Likes> likesList) {

        Map<String, Integer> userLikeStatsMap = new HashMap<>();
        int newLikes = 0;
        int totalLikes = 0;
        int iLike = 0;

        for (Likes like : likesList) {

            if (like.getToUser().getUuidId().equals(userUuid)) {

                if (!like.isChecked()) {
                    newLikes++;
                }
                totalLikes++;
            } else if (like.getFromUser().getUuidId().equals(userUuid)) {

                iLike++;
            }
        }

        userLikeStatsMap.put("newLikes", newLikes);
        userLikeStatsMap.put("totalLikes", totalLikes);
        userLikeStatsMap.put("iLike", iLike);

        return userLikeStatsMap;
    }

    /**
     * Отправить массовое уведомление (если нужно всем онлайн)
     */
    @Override
    public void broadcastToAll(String message) {

        messagingTemplate.convertAndSend(BROADCAST_TOPIC, message);
    }

    /**
     * Отправить конкретному пользователю
     */
    @Override
    public void sendToUser(UUID userUuid, Object payload) {

        String userTopic = String.format(USER_TOPIC, userUuid);
        messagingTemplate.convertAndSend(userTopic, payload);
    }
}