package com.spandev.dating.listeners;

import com.spandev.dating.events.PendingDescriptionCountChangedEvent;
import com.spandev.dating.events.PendingPhotosCountChangedEvent;
import com.spandev.dating.events.PendingTextsCountChangedEvent;
import com.spandev.dating.events.PendingVideosCountChangedEvent;
import com.spandev.dating.ws.iface.StaffNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class ModerationListener {

    private final StaffNotificationService staffNotificationService;

    @Async("notificationExecutor")
    @TransactionalEventListener(PendingTextsCountChangedEvent.class)
    public void handlePendingTextsCountChangedEvent() {

        staffNotificationService.sendNewPendingTextsCnt();
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(PendingDescriptionCountChangedEvent.class)
    public void handlePendingDescriptionCountChangedEvent() {

        staffNotificationService.sendNewPendingDescriptionCnt();
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(PendingPhotosCountChangedEvent.class)
    public void handlePendingPhotosCountChangedEvent() {

        staffNotificationService.sendNewPendingPhotosCnt();
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(PendingVideosCountChangedEvent.class)
    public void handlePendingVideosCountChangedEvent() {

        staffNotificationService.sendNewPendingVideosCnt();
    }
}
