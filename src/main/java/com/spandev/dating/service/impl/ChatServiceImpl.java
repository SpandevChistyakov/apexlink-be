package com.spandev.dating.service.impl;

import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.messages.MessageType;
import com.spandev.dating.repository.FavoriteRepository;
import com.spandev.dating.repository.MessageRepository;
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

    private final UserUtil userUtil;

    private final FavoriteRepository favoriteRepository;

    private final UrlProviderService urlProviderService;

    @Override
    public List<ChatPreview> getChatPreviewList(User currentUser) {

        List<Object[]> msgList = messageRepository.findChatPreviewsRaw(currentUser.getId());
        return mapChats(msgList, currentUser);
    }

    private List<ChatPreview> mapChats(List<Object[]> msgList, User currentUser) {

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
            // arr[8] = unread_cnt (Integer)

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
            if (arr[8] != null) {
                if (arr[8] instanceof Number) {
                    unreadCnt = ((Number) arr[8]).intValue();
                } else if (arr[8] instanceof String) {
                    try {
                        unreadCnt = Integer.parseInt((String) arr[8]);
                    } catch (NumberFormatException e) {
                        log.warn("Cannot parse unreadCnt: {}", arr[8]);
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

        return previews;
    }
}