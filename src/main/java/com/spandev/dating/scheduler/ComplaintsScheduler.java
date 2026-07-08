package com.spandev.dating.scheduler;

import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.RestrictionType;
import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class ComplaintsScheduler {

    private final TicketRepository ticketRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    @Scheduled(fixedDelay = 30_000)
    public void updateComplaintsCntForModerators() {

        log.debug("Запущен процесс обновления количества жалоб");
        Instant delPoint = Instant.now().minus(30, ChronoUnit.MINUTES);

        int actualComplaintsCnt = ticketRepository.findComplaintsCnt(delPoint, DeletionReason.USER_REQUEST);

        log.info("Найдено {} записей в таблице tickets. Обновляем счётчики", actualComplaintsCnt);
        eventPublisher.publishEvent(new TicketEvent());
    }
}
