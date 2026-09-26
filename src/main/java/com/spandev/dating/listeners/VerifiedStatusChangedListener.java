package com.spandev.dating.listeners;

import com.spandev.dating.dto.user.VerificationStatusDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.events.UpdatePhotoVerificationStatusEvent;
import com.spandev.dating.events.UserVerifiedEvent;
import com.spandev.dating.events.VerificationStatusDtoChangedEvent;
import com.spandev.dating.events.VerifiedStatusChangedEvent;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.VerificationStatusService;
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
public class VerifiedStatusChangedListener {

    private final UserUtilNotificationService utilNotificationService;

    private final UserRepository userRepository;

    private final VerificationStatusService verificationStatusService;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handlePendingTextsCountChangedEvent(VerifiedStatusChangedEvent event) {

        Boolean verified = userRepository.findByIdVerified(event.getUserUuid());
        utilNotificationService.sendVerifiedStatus(event.getUserUuid(), verified);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUserVerifiedEvent(UserVerifiedEvent event) {

        utilNotificationService.sendUserVerifiedEvent(event);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUpdatePhotoVerificationStatusEvent(UpdatePhotoVerificationStatusEvent event) {

        utilNotificationService.sendUpdatePhotoVerificationStatusEvent(event);
    }

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleUpdatePhotoVerificationStatusEvent(VerificationStatusDtoChangedEvent event) {

        User user = userRepository.findByUuidId(event.getUserUuid()).orElseThrow();
        VerificationStatusDto dto = verificationStatusService.getVerificationStatus(user);
        dto.setRecipientUuid(event.getUserUuid());
        utilNotificationService.sendUpdateVerificationDataEvent(dto);
    }
}
