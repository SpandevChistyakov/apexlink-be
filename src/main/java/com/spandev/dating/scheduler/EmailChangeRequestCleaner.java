package com.spandev.dating.scheduler;

import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.enums.EmailHolderType;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import com.spandev.dating.repository.EmailRegistryRepository;
import com.spandev.dating.repository.ReservedUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailChangeRequestCleaner {

    private final EmailRegistryRepository emailRegistryRepository;

    private final ChangeEmailRequestRepository emailRequestRepository;

    private final ReservedUserRepository reservedUserRepository;

    @Value("${app.email-change-confirmation-code-ttl}")
    private int emailChangeConfirmationCodeTtl;

    /**
     * Чистит просроченные записи из email_registry.
     * Сначала удаляет связанные ReservedUser, потом записи из реестра.
     * Запускается каждые 10 минут.
     */
    @Scheduled(fixedDelay = 10 * 60 * 1000)
    @Transactional
    public void cleanupExpiredEmails() {

        Instant now = Instant.now();

        // 1. Находим просроченные email_hash из реестра
        // 2. Удаляем связанные ReservedUser
        int deletedReserved = reservedUserRepository.deleteExpiredReservedUsers(now);

        // 3. Удаляем просроченные записи из реестра
        int deletedRegistry = emailRegistryRepository.deleteExpired(now);

        if (deletedReserved > 0 || deletedRegistry > 0) {
            log.info("Email registry cleanup: удалено reserved_users={}, email_registry={}",
                    deletedReserved, deletedRegistry);
        }


        Instant _15minutesAgo = Instant.now().minus(emailChangeConfirmationCodeTtl, ChronoUnit.SECONDS);
        List<ChangeEmailRequest> requestList = emailRequestRepository.findAllNotCompletedAndNotConfirmed(_15minutesAgo);
        for (ChangeEmailRequest request : requestList) {

            log.debug("Закрываю ChangeEmailRequest id={} (не подтверждён за 15 минут)", request.getId());
            emailRegistryRepository.release(request.getNewEmailHash(), EmailHolderType.CHANGE_REQUEST.getId());
            request.setCompleted(true).setSuccess(false);
            emailRequestRepository.save(request);
        }

        if (!requestList.isEmpty()) {
            log.info("Change email cleanup: обработано {} запросов", requestList.size());
        }
    }
}
