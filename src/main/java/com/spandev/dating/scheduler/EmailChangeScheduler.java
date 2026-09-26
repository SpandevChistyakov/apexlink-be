package com.spandev.dating.scheduler;

import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.entity.User;
import com.spandev.dating.enums.EmailHolderType;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import com.spandev.dating.repository.EmailRegistryRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.UserCacheService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmailChangeScheduler {

    private final ChangeEmailRequestRepository emailRequestRepository;

    private final UserRepository userRepository;

    private final UserCacheService userCacheService;

    private final EmailRegistryRepository emailRegistryRepository;

    @Value("${app.change-email-ttl}")
    private int changeEmailTtl;

    @Value("${app.email-change-confirmation-code-ttl}")
    private int emailChangeConfirmationCodeTtl;

    @Scheduled(fixedDelay = 1800_000)  // 30 минут
    @Transactional
    public void checkExpiredRequests() {

        log.debug("Проверка истекших запросов на смену email...");

        Instant timePoint = Instant.now().minusSeconds(changeEmailTtl);
        List<ChangeEmailRequest> requests = emailRequestRepository.findAllNotCompleted(timePoint);

        if (requests.isEmpty()) {
            log.debug("Истекших запросов не найдено");
            return;
        }

        log.info("Найдено {} истекших запросов", requests.size());

        for (ChangeEmailRequest request : requests) {
            try {

                processRequest(request);
            } catch (Exception e) {

                log.error("Ошибка обработки ключа {}: {}", request.getId(), e.getMessage());
            }
        }
    }

    private void processRequest(ChangeEmailRequest request) {

        try {

            if (request.isCompleted()) {

                log.debug("Запрос с ID {} уже выполнен. Пропускаю", request.getId());
                return;
            }

            Instant created = request.getCreatedAt();
            Instant confirmed = request.getCodeConfirmed();

            boolean notConfirmed = confirmed == null || created.plusSeconds(emailChangeConfirmationCodeTtl).isBefore(confirmed);

            ChangeEmailRequest managedRequest = emailRequestRepository.findById(request.getId()).orElseThrow();

            // если запрос не подтверждён, то просто завершаю процесс
            if (notConfirmed) {

                log.info("ОШИБКА! Запрос не подтверждён. Завершаю процесс с ID {}", request.getId());
                managedRequest
                        .setCompleted(true)
                        .setSuccess(false);

                emailRegistryRepository
                        .release(request.getNewEmailHash(), EmailHolderType.CHANGE_REQUEST.getId());
            }
            // если запрос подтверждён, то обновляю Email пользователя и завершаю процесс
            else {

                log.info("Запрос подтверждён. Изменяю email, завершаю процесс с ID {}", request.getId());
                User user = userRepository.findByEmailHash(request.getOldEmailHash()).orElseThrow(
                        () -> new UserNotFoundException("Не могу найти пользователя с email " + request.getOldEmailHash())
                );

                // 1. Переводим новый email в USER
                int updated = emailRegistryRepository.transferToUser(request.getNewEmailHash(), user.getId());
                if (updated == 0) {
                    log.error("email_registry entry missing for {}", request.getNewEmailHash());
                    throw new IllegalStateException("Registry desync");
                }

                // 2. Освобождаем старый email
                emailRegistryRepository.release(request.getOldEmailHash(), EmailHolderType.USER.getId());

                // 3. Обновляем email
                user
                        .setEmailIv(request.getNewEmailIv())
                        .setEmailEncrypted(request.getNewEmailEncrypted())
                        .setEmailHash(request.getNewEmailHash());

                userCacheService.evictProfileCache(user.getUuidId());
                managedRequest.setCompleted(true).setSuccess(true);
            }
        } catch (Exception e) {

            log.error("Ошибка обработки запроса {}: {}", request.getId(), e.getMessage(), e);
            // Можно добавить retry логику или dead letter queue
        }
    }

}