package com.spandev.dating.listeners;

import com.spandev.dating.events.UserContentOperationEvent;
import com.spandev.dating.ws.iface.UserUtilNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserContentOperationListener {

    private final UserUtilNotificationService utilNotificationService;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserContentOperationEvent(UserContentOperationEvent event) {

        utilNotificationService.sendUserContentOperation(event);
    }
}
