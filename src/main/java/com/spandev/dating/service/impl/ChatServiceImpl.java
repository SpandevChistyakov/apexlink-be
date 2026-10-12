package com.spandev.dating.service.impl;

import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.ClearChatEvent;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.FavoriteRepository;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.ChatService;
import com.spandev.dating.service.iface.UrlProviderService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.RedisHealthCheck;
import com.spandev.dating.service.util.UserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatServiceImpl implements ChatService {

    private final MessageRepository messageRepository;

    private final UserService userService;

    private final UserRepository userRepository;

    private final UserUtil userUtil;

    private final FavoriteRepository favoriteRepository;

    private final UrlProviderService urlProviderService;

    private final RedisHealthCheck redisHealthCheck;

    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.founder-uuid}")
    private UUID founderUuid;

    @Override
    public List<ChatPreview> getChatPreviewList(User currentUser, UUID currentChatId) {

        List<Object[]> msgList = messageRepository.findChatPreviewsRaw(currentUser.getId());
        return mapChats(msgList, currentUser, currentChatId);
    }

    private List<ChatPreview> mapChats(List<Object[]> msgList, User currentUser, UUID currentChatId) {

        boolean redisAlive = redisHealthCheck.isRedisAvailable();
        List<ChatPreview> previews = buildPreview(msgList, currentUser, redisAlive);
        enrichList(previews, currentChatId, currentUser);
        return previews;
    }

    private List<ChatPreview> buildPreview(List<Object[]> msgList, User currentUser, boolean redisAlive) {

        List<ChatPreview> previews = new ArrayList<>();
        for (Object[] arr : msgList) {

            // arr[0] = initiatorId (Long)
            // arr[1] = content (String)
            // arr[2] = createdAt (Instant)
            // arr[3] = checked (Boolean)
            // arr[4] = deleted (Instant)
            // arr[5] = client_message_id (UUID)
            // arr[6] = user_name (String)
            // arr[7] = user_uuid (UUID)
            // arr[8] = birth_date (Date/LocalDate)
            // arr[9] = gender (Integer)
            // arr[10] = unread_cnt (Integer)

            Long initiatorId = ((Number) arr[0]).longValue();
            String content = (String) arr[1];
            Instant createdAt = (Instant) arr[2];
            Boolean checked = (Boolean) arr[3];
            Instant deletedAt = (Instant) arr[4];
            UUID clientMessageId = (UUID) arr[5];
            String userName = (String) arr[6];

            UUID chatId = null;
            if (arr[7] instanceof UUID) {
                chatId = (UUID) arr[7];
            } else if (arr[7] instanceof String) {
                chatId = UUID.fromString((String) arr[7]);
            }

            LocalDate birthDate = null;
            if (arr[8] instanceof java.sql.Date) {
                birthDate = ((java.sql.Date) arr[8]).toLocalDate();
            } else if (arr[8] instanceof LocalDate) {
                birthDate = (LocalDate) arr[8];
            }

            int gender = ((Number) arr[9]).intValue();
            int unreadCnt = ((Number) arr[10]).intValue();

            boolean isMine = initiatorId.equals(currentUser.getId());
            boolean isFavorite = chatId != null &&
                    favoriteRepository.isUserInFavorites(currentUser.getUuidId(), chatId);

            String thumbnailLink;
            if (founderUuid.equals(currentUser.getUuidId())) {

                thumbnailLink = null;
            } else {

                if (redisAlive) {
                    thumbnailLink = urlProviderService.getThumbnailLink(chatId);
                } else {
                    thumbnailLink = urlProviderService.getThumbnailLinkCD(chatId);
                }
            }

            int age = founderUuid.equals(chatId) ? 0 : userUtil.getFullYears(birthDate);
            ChatPreview preview = new ChatPreview()
                    .setChatId(chatId)
                    .setUnreadCnt(unreadCnt)
                    .setRecipient(
                            new ChatPreview.Recipient()
                                    .setName(userName)
                                    .setUuid(chatId)
                                    .setGender(gender)
                                    .setFavorite(isFavorite)
                                    .setAge(age)
                                    .setAvatarUrl(chatId != null ? thumbnailLink : null)
                                    .setLastActive(chatId != null ? userService.getLastActive(chatId) : null)
                    )
                    .setLastMessage(
                            new ChatPreview.LastMessage()
                                    .setClientMessageId(clientMessageId)
                                    .setContent(content)
                                    .setCreatedAt(createdAt)
                                    .setChecked(checked)
                                    .setDeleted(deletedAt != null)
                                    .setMine(isMine)
                    );

            previews.add(preview);
        }

        return previews;
    }

    private void enrichList(List<ChatPreview> previews, UUID currentChatId, User currentUser) {

        // currentChatId == null значит, что конкретный чат на фронте не выбран
        // клик на "Сообщения" - просто переход в интерфейс чата
        if (currentChatId == null) return;

        ChatPreview preview = previews.stream()
                .filter(e -> e.getChatId().equals(currentChatId))
                .findFirst()
                .orElse(null);

        // preview == null значит, что текущий пользователь хочет инициировать чат
        // т.е. сообщений еще нет
        if (preview == null) {
            User user = userRepository.findByUuidId(currentChatId)
                    .orElseThrow(UserNotFoundException::new);
            boolean isFavorite = favoriteRepository.isUserInFavorites(
                    currentUser.getUuidId(), currentChatId);

            int age = founderUuid.equals(user.getUuidId()) ? 0 : userUtil.getFullYears(user.getBirthDate());
            ChatPreview newPreview = new ChatPreview()
                    .setChatId(currentChatId)
                    .setUnreadCnt(0)
                    .setRecipient(
                            new ChatPreview.Recipient()
                                    .setName(user.getName())
                                    .setUuid(user.getUuidId())
                                    .setGender(user.getGender().getId())
                                    .setFavorite(isFavorite)
                                    .setAge(age)
                                    .setAvatarUrl(urlProviderService.getThumbnailLink(currentChatId))
                                    .setLastActive(userService.getLastActive(currentChatId))
                    );

            previews.addFirst(newPreview);
        }
    }

    @Override
    @Transactional
    public void clearChat(UUID chatId, User currentUser) {

        int unreadCnt = messageRepository.findChatMsgCnt(chatId, currentUser.getUuidId());
        messageRepository.clearChat(currentUser.getUuidId(), chatId);
        eventPublisher.publishEvent(
                new ClearChatEvent()
                        .setUserUuid(currentUser.getUuidId())
                        .setRecipientUuid(chatId)
                        .setUnreadCnt(unreadCnt)
        );
        log.debug("Chat cleared successfully. Event published");
    }
}