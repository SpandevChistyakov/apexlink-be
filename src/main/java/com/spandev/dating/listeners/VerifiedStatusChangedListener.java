package com.spandev.dating.listeners;

import com.spandev.dating.events.UserVerifiedEvent;
import com.spandev.dating.events.VerifiedStatusChangedEvent;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.ws.iface.UserUtilNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class VerifiedStatusChangedListener {

    private final UserUtilNotificationService utilNotificationService;

    private final UserRepository userRepository;

    @Async("notificationExecutor")
    @TransactionalEventListener(VerifiedStatusChangedEvent.class)
    public void handlePendingTextsCountChangedEvent(VerifiedStatusChangedEvent event) {

        Boolean verified = userRepository.findByIdVerified(event.getUserUuid());
        utilNotificationService.sendVerifiedStatus(event.getUserUuid(), verified);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(UserVerifiedEvent.class)
    public void handleUserVerifiedEvent(UserVerifiedEvent event) {

        utilNotificationService.sendUserVerifiedEvent(event);
    }
}
