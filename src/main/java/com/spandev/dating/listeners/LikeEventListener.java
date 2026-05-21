package com.spandev.dating.listeners;

import com.spandev.dating.events.LikeProcessedEvent;
import com.spandev.dating.ws.iface.WebSocketNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class LikeEventListener {

    private final WebSocketNotificationService notificationService;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleLikeProcessed(LikeProcessedEvent event) {

        log.info("Транзакция закоммичена, отправляю уведомление");

        try {

            notificationService.sendNewLikeNotification(event.getRequestDto());
        } catch (Exception e) {

            log.error("Ошибка при отправке уведомления, но лайк уже сохранен", e);
        }
    }
}
