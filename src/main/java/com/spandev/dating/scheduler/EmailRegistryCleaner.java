package com.spandev.dating.scheduler;

import com.spandev.dating.repository.EmailRegistryRepository;
import com.spandev.dating.repository.ReservedUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class EmailRegistryCleaner {

    private final EmailRegistryRepository emailRegistryRepository;

    private final ReservedUserRepository reservedUserRepository;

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
    }
}
