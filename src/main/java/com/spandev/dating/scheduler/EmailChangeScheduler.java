package com.spandev.dating.scheduler;

import com.spandev.dating.entity.ChangeEmailRequest;
import com.spandev.dating.repository.ChangeEmailRequestRepository;
import com.spandev.dating.service.iface.ChangeEmailService;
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

    private final ChangeEmailService changeCredentialsService;

    @Value("${app.change-email-ttl}")
    private int changeEmailTtl;

    @Scheduled(fixedDelay = 600_000)  // 10 минут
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

                processRequestAsync(request);
            } catch (Exception e) {

                log.error("Ошибка обработки ключа {}: {}", request.getId(), e.getMessage());
            }
        }
    }

    private void processRequestAsync(ChangeEmailRequest request) {

        try {
            processExpiredRequest(request);
        } catch (Exception e) {
            log.error("Ошибка обработки запроса {}: {}", request.getId(), e.getMessage(), e);
            // Можно добавить retry логику или dead letter queue
        }
    }

    @Transactional
    public void processExpiredRequest(ChangeEmailRequest request) {

        log.debug("Обработка истекшего запроса на смену email: {}", request.getId());

        // Выполняем автоматическую смену email
        changeCredentialsService.completeEmailChangeAutomatically(request);

        log.debug("Запрос {} успешно обработан (автоматическая смена email)", request.getId());
    }

}