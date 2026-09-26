package com.spandev.dating.listeners;

import com.spandev.dating.events.NewEmailEvent;
import com.spandev.dating.service.iface.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import static com.spandev.dating.constant.Constants.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailEventListener {

    private final EmailService emailService;

    @Async("notificationExecutor")
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void handleMessageEvent(NewEmailEvent event) {

        try {

            if (CHANGE_EMAIL.equals(event.getType())) {

                emailService.sendChangeEmailRequest(
                        event.getEmail(),
                        event.getToken()
                );
            } else if (CHANGE_EMAIL_NOTIFICATION_TO_OLD_EMAIL.equals(event.getType())) {

                emailService.sendChangeEmailNotificationToOldMail(
                        event.getConfirmToken(),
                        event.getCancelToken(),
                        event.getNewEmail(),
                        event.getOldEmail()
                );
            } else if (CHANGE_PASSWORD_REQUEST.equals(event.getType())) {

                emailService.sendChangePasswordInstruction(
                        event.getEmail(),
                        event.getConfirmToken(),
                        event.getCancelToken()
                );
            }
        } catch (Exception e) {
            log.error("Не удалось отправить письмо. email={}, type={}",
                    event.getEmail(), event.getType(), e);
        }
    }
}
