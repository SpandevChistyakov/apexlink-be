package com.spandev.dating.listeners;

import com.spandev.dating.dto.messages.EmojiDto;
import com.spandev.dating.dto.messages.ReactionDto;
import com.spandev.dating.events.*;
import com.spandev.dating.repository.OutboxMessageRepository;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.ws.iface.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEventListener {

    private final WebSocketNotificationService notificationService;

    private final OutboxMessageRepository outboxMessageRepository;

    private final CacheUtil cacheUtil;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleMessageEvent(MessageEvent event) {

        log.info("Transaction commited. Start sending message");

        notificationService.sendNewMessageNotification(event.getMessageData());
        outboxMessageRepository.deleteByAggregateId(event.getMessageData().getId());
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleEditMessageEvent(EditMessageEvent event) {

        log.info("About to send edit message notification");

        notificationService.sendEditMessageNotification(event);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMessageEvent(ChatMessagesReadEvent event) {

        notificationService.sendChatReadNotification(event);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMessageEvent(DeleteMessageEvent event) {

        notificationService.sendDeleteMessageNotification(event);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleClearChatEvent(ClearChatEvent event) {

        notificationService.sendClearChatNotification(event);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMessageReactionEvent(MessageReactionEvent event) {

        List<EmojiDto> emojiMap = cacheUtil.buildReactionMap(event.getClientMessageId());

        notificationService.sendMessageReactionNotification(
                new ReactionDto()
                        .setChatId(event.getChatMateUuid())
                        .setClientMessageId(event.getClientMessageId())
                        .setUserUuid(event.getCurrentUserUuid())
                        .setEmojis(emojiMap)
                        .setType("messageReaction")
        );
    }
}
