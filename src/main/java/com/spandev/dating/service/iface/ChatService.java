package com.spandev.dating.service.iface;

import com.spandev.dating.dto.messages.ChatPreview;
import com.spandev.dating.entity.User;

import java.util.List;
import java.util.UUID;

public interface ChatService {

    List<ChatPreview> getChatPreviewList(User currentUser, UUID chatId);

    void clearChat(UUID chatId, User currentUser);
}
