package com.spandev.dating.listeners;

import com.spandev.dating.dto.moderation.FieldModerationStatsDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.TextModeratedEvent;
import com.spandev.dating.service.util.FieldModerationStatsUtil;
import com.spandev.dating.ws.iface.TextModeratedNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class TextModeratedListener {

    private final TextModeratedNotificationService notificationService;

    private final FieldModerationStatsUtil statsUtil;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleTextModeratedEvent(TextModeratedEvent event) {

        User user = event.getModeration().getUser();
        FieldModerationStatsDto dto = statsUtil.getStats(user.getUuidId());
        notificationService.sendNewStats(user, dto);
    }
}
