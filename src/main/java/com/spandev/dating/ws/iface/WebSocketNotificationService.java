package com.spandev.dating.ws.iface;

import com.spandev.dating.dto.messages.ReactionDto;
import com.spandev.dating.events.ChatMessagesReadEvent;
import com.spandev.dating.events.DeleteMessageEvent;
import com.spandev.dating.events.EditMessageEvent;
import com.spandev.dating.events.UserNotificationEvent;
import com.spandev.dating.service.kafka.dto.KafkaChatMessage;
import com.spandev.dating.service.kafka.dto.ViewProfileNotificationDto;

public interface WebSocketNotificationService {

    void sendProfileViewNotification(ViewProfileNotificationDto viewProfileDto);

    void sendNewMessageNotification(KafkaChatMessage messageData);

    void sendNewUserNotification(UserNotificationEvent event);

    void broadcastToAll(String message);

    void sendChatReadNotification(ChatMessagesReadEvent event);

    void sendMessageReactionNotification(ReactionDto reactionDto);

    void sendEditMessageNotification(EditMessageEvent event);

    void sendDeleteMessageNotification(DeleteMessageEvent event);
}
