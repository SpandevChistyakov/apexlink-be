package com.spandev.dating.scheduler;

import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.scheduler.util.PersonalTicketsPersistence;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
@RequiredArgsConstructor
public class ComplaintsScheduler {

    private final TicketRepository ticketRepository;

    private final PersonalTicketsPersistence persistenceHelper;

    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.personal-queue-ttl}")
    private int personalQueueTtl;

    @Transactional
    @Scheduled(fixedDelay = 30_000)
    public void updateComplaintsCntForModerators() {

        log.debug("Запущен процесс обновления количества жалоб");

        persistenceHelper.updatePersonalQueue(personalQueueTtl);
        int actualComplaintsCnt = ticketRepository.findComplaintsCnt(DeletionReason.USER_REQUEST);
        int actualSupportCnt = ticketRepository.findSupportCnt();

        log.debug("Найдено {} записей в таблице tickets. Обновляем счётчики", actualComplaintsCnt);
        eventPublisher.publishEvent(
                new TicketEvent()
                        .setSupportCnt(actualSupportCnt)
                        .setComplaintsCnt(actualComplaintsCnt)
        );
    }
}
