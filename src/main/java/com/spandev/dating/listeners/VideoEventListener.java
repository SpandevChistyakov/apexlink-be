package com.spandev.dating.listeners;

import com.spandev.dating.events.VideoModeratedEvent;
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
public class VideoEventListener {

    private final UserUtilNotificationService userNotificationService;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleVideoModeratedEvent(VideoModeratedEvent event) {

        userNotificationService.sendVideoModerationResult(event);
    }
}
