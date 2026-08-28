package com.spandev.dating.service.iface;

import com.spandev.dating.dto.messages.ChatMessagesResponse;
import com.spandev.dating.dto.messages.ChatRequestParams;
import com.spandev.dating.dto.messages.MessageDto;
import com.spandev.dating.entity.User;

import java.util.UUID;

public interface UserMessageService {

    void processMessage(MessageDto msgDto, User currentUser);

    void processEditMessage(MessageDto msgDto, User currentUser);

    void setMessagesRead(UUID chatId, User currentUser);

    ChatMessagesResponse getChatMessages(ChatRequestParams params, User currentUser);

    int getUnreadTotal(User currentUser);

    void deleteMessage(UUID clientMessageId, User currentUser);

    void clearChat(UUID chatId, User currentUser);
}
