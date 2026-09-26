package com.spandev.dating.listeners;

import com.spandev.dating.events.ticket.AutoCloseTicketEvent;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.ws.iface.ticket.StaffMessageNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AutoCloseTicketEventListener {

    private final TicketMessageRepository messageRepository;

    private final StaffMessageNotification messageNotification;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMessageEvent(AutoCloseTicketEvent event) {

        try {

            UUID recipientUuid = event.getRecipientUuid();
            int newMessages = messageRepository.findUnreadMessagesCntByTicketAuthor(recipientUuid);
            event.setNewMessagesCnt(newMessages);

            messageNotification.sendNewTicketMessagesCnt(event);
        } catch (Exception e) {

            log.error("Ошибка при отправке уведомления", e);
        }
    }
}
