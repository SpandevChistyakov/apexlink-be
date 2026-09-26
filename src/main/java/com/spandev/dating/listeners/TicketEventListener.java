package com.spandev.dating.listeners;

import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.ws.iface.ticket.ComplaintNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketEventListener {

    private final ComplaintNotification complaintNotification;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMessageEvent(TicketEvent event) {

        try {

            complaintNotification.sendNewTicketNotificationCnt(event);
        } catch (Exception e) {

            log.error("Ошибка при отправке уведомления, но жалоба уже сохранена", e);
        }
    }
}
