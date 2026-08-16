package com.spandev.dating.service.impl;

import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.messages.MessageType;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.FavoriteRepository;
import com.spandev.dating.repository.MessageRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.ChatService;
import com.spandev.dating.service.iface.UrlProviderService;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.service.util.UserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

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

    @Override
    public List<ChatPreview> getChatPreviewList(User currentUser, UUID currentChatId) {

        List<Object[]> msgList = messageRepository.findChatPreviewsRaw(currentUser.getId());
        return mapChats(msgList, currentUser, currentChatId);
    }

    private List<ChatPreview> mapChats(List<Object[]> msgList, User currentUser, UUID currentChatId) {

        List<ChatPreview> previews = new ArrayList<>();
        Long currentUserId = currentUser.getId();

        for (Object[] arr : msgList) {

            // arr[0] = initiatorId (Long)
            // arr[1] = content (String)
            // arr[2] = messageType (Integer)
            // arr[3] = createdAt (Instant)
            // arr[4] = checked (Boolean)
            // arr[5] = user_name (String)
            // arr[6] = user_uuid (UUID)
            // arr[7] = birth_date (LocalDate)
            // arr[8] = gender (Integer)
            // arr[9] = unread_cnt (Integer)

            // ===== initiatorId =====
            Long initiatorId = null;
            if (arr[0] != null) {
                if (arr[0] instanceof Number) {
                    initiatorId = ((Number) arr[0]).longValue();
                } else if (arr[0] instanceof String) {
                    try {
                        initiatorId = Long.parseLong((String) arr[0]);
                    } catch (NumberFormatException e) {
                        log.warn("Cannot parse initiatorId: {}", arr[0]);
                    }
                }
            }

            // ===== content =====
            String content = (String) arr[1];

            // ===== messageType =====
            Integer messageTypeId = null;
            if (arr[2] != null) {
                if (arr[2] instanceof Number) {
                    messageTypeId = ((Number) arr[2]).intValue();
                } else if (arr[2] instanceof String) {
                    try {
                        messageTypeId = Integer.parseInt((String) arr[2]);
                    } catch (NumberFormatException e) {
                        log.warn("Cannot parse messageType: {}", arr[2]);
                    }
                }
            }

            Instant createdAt = (Instant) arr[3];
            Boolean checked = (Boolean) arr[4];
            String userName = (String) arr[5];

            // ===== user_uuid =====
            UUID chatId = null;
            if (arr[6] != null) {
                if (arr[6] instanceof UUID) {
                    chatId = (UUID) arr[6];
                } else if (arr[6] instanceof String) {
                    try {
                        chatId = UUID.fromString((String) arr[6]);
                    } catch (IllegalArgumentException e) {
                        log.warn("Cannot parse UUID: {}", arr[6]);
                    }
                }
            }

            // ===== birth_date =====
            LocalDate birthDate = null;
            if (arr[7] != null) {
                if (arr[7] instanceof java.sql.Date) {
                    birthDate = ((java.sql.Date) arr[7]).toLocalDate();
                } else if (arr[7] instanceof LocalDate) {
                    birthDate = (LocalDate) arr[7];
                }
            }

            // ===== unreadCnt =====
            int unreadCnt = 0;
            if (arr[9] != null) {
                if (arr[9] instanceof Number) {
                    unreadCnt = ((Number) arr[9]).intValue();
                } else if (arr[9] instanceof String) {
                    try {
                        unreadCnt = Integer.parseInt((String) arr[9]);
                    } catch (NumberFormatException e) {
                        log.warn("Cannot parse unreadCnt: {}", arr[9]);
                    }
                }
            }

            boolean isMine = initiatorId != null && initiatorId.equals(currentUserId);
            boolean isFavorite = chatId != null && favoriteRepository.isUserInFavorites(currentUser.getUuidId(), chatId);

            ChatPreview preview = new ChatPreview()
                    .setChatId(chatId)
                    .setUnreadCnt(unreadCnt)
                    .setRecipient(
                            new ChatPreview.Recipient()
                                    .setName(userName)
                                    .setUuid(chatId)
                                    .setGender((int) arr[8])
                                    .setFavorite(isFavorite)
                                    .setAge(userUtil.getFullYears(birthDate))
                                    .setAvatarUrl(chatId != null ? urlProviderService.getThumbnailLink(chatId) : null)
                                    .setLastActive(chatId != null ? userService.getLastActive(chatId) : null)
                    )
                    .setLastMessage(
                            new ChatPreview.LastMessage()
                                    .setContent(content)
                                    .setType(messageTypeId != null ? MessageType.fromId(messageTypeId) : null)
                                    .setCreatedAt(createdAt)
                                    .setChecked(checked != null && checked)
                                    .setMine(isMine)
                    );

            previews.add(preview);
        }
        enrichList(previews, currentChatId, currentUser);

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

        // preview == null значит, что текущий пользователь хочем инициировать чат
        // т.е. сообщений еще нет
        if (preview == null) {

            User user = userRepository.findByUuidId(currentChatId).orElseThrow(UserNotFoundException::new);
            boolean isFavorite = favoriteRepository.isUserInFavorites(currentUser.getUuidId(), currentChatId);

            ChatPreview newPreview = new ChatPreview()
                    .setChatId(currentChatId)
                    .setUnreadCnt(0)
                    .setRecipient(
                            new ChatPreview.Recipient()
                                    .setName(user.getName())
                                    .setUuid(user.getUuidId())
                                    .setGender(user.getGender().getId())
                                    .setFavorite(isFavorite)
                                    .setAge(userUtil.getFullYears(user.getBirthDate()))
                                    .setAvatarUrl(urlProviderService.getThumbnailLink(currentChatId))
                                    .setLastActive(userService.getLastActive(currentChatId))
                    );

            previews.addFirst(newPreview);
        }
    }
}