package com.spandev.dating.listeners;

import com.spandev.dating.events.BlockUserEvent;
import com.spandev.dating.events.UnblockUserEvent;
import com.spandev.dating.events.UserRestrictionEvent;
import com.spandev.dating.ws.iface.RestrictionNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class UserRestrictionEventListener {

    private final RestrictionNotificationService notificationService;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserRestrictionEvent(UserRestrictionEvent event) {

        notificationService.sendNewRestrictionEvent(event);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserRestrictionEvent(UnblockUserEvent event) {

        notificationService.sendUnblockUserEvent(event);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserRestrictionEvent(BlockUserEvent event) {

        notificationService.sendBlockUserEvent(event);
    }
}
