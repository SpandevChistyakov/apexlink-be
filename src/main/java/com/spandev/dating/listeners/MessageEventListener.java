package com.spandev.dating.listeners;

import com.spandev.dating.events.ChatMessagesReadEvent;
import com.spandev.dating.events.MessageEvent;
import com.spandev.dating.repository.OutboxMessageRepository;
import com.spandev.dating.ws.iface.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class MessageEventListener {

    private final WebSocketNotificationService notificationService;

    private final OutboxMessageRepository outboxMessageRepository;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleMessageEvent(MessageEvent event) {

        log.info("Транзакция закоммичена, отправляю уведомление");

        try {

            notificationService.sendNewMessageNotification(event.getMessageData());
            outboxMessageRepository.deleteByAggregateId(event.getMessageData().getId());
        } catch (Exception e) {

            log.error("Ошибка при отправке уведомления, но лайк уже сохранен", e);
        }
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(ChatMessagesReadEvent.class)
    public void handleMessageEvent(ChatMessagesReadEvent event) {

        notificationService.sendChatReadNotification(event);
    }
}
