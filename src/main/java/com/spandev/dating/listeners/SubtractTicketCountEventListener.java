package com.spandev.dating.listeners;

import com.spandev.dating.events.ticket.SubtractTicketCountEvent;
import com.spandev.dating.ws.iface.ticket.StaffMessageNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class SubtractTicketCountEventListener {

    private final StaffMessageNotification messageNotification;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMessageEvent(SubtractTicketCountEvent event) {

        try {

            messageNotification.sendSubtractedPersonalQueueCnt(event);
        } catch (Exception e) {

            log.error("Ошибка при отправке уведомления", e);
        }
    }
}
