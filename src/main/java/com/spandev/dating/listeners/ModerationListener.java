package com.spandev.dating.listeners;

import com.spandev.dating.events.*;
import com.spandev.dating.ws.iface.StaffNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class ModerationListener {

    private final StaffNotificationService staffNotificationService;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePendingTextsCountChangedEvent(PendingTextsCountChangedEvent ignored) {

        staffNotificationService.sendNewPendingTextsCnt();
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePendingDescriptionCountChangedEvent(PendingDescriptionCountChangedEvent ignored) {

        staffNotificationService.sendNewPendingDescriptionCnt();
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePendingPhotosCountChangedEvent(PendingPhotosCountChangedEvent ignored) {

        staffNotificationService.sendNewPendingPhotosCnt();
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePendingVideosCountChangedEvent(PendingVideosCountChangedEvent ignored) {

        staffNotificationService.sendNewPendingVideosCnt();
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleNewVerificationPhotoEvent(NewVerificationPhotoEvent ignored) {

        staffNotificationService.sendNewVerificationPhotoEvent();
    }
}
