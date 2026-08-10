package com.spandev.dating.scheduler.util;

import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.enums.ticket.TicketType;
import com.spandev.dating.events.ticket.SubtractTicketCountEvent;
import com.spandev.dating.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.spandev.dating.constant.Constants.COMPLAINT_TYPE;
import static com.spandev.dating.constant.Constants.SUPPORT_TYPE;

@Service
@Slf4j
@RequiredArgsConstructor
public class PersonalTicketsPersistence {

    private final TicketRepository ticketRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updatePersonalQueue(int personalQueueTtl) {

        log.debug("Запущен процесс обнуления персональных очередей");
        Instant timePoint = Instant.now().minus(personalQueueTtl, ChronoUnit.SECONDS);
        List<Ticket> personalTickets = ticketRepository.findAllExpiredInPersonalQueue(timePoint);

        if (personalTickets.isEmpty()) return;

        // Группируем по assignedTo и ticketType, считаем количество
        Map<UUID, Map<String, Integer>> subtractMap = personalTickets.stream()
                .collect(Collectors.groupingBy(
                        ticket -> ticket.getAssignedTo().getUuidId(),
                        Collectors.groupingBy(
                                ticket -> getTicketTypeKey(ticket.getTicketType()),
                                Collectors.summingInt(ticket -> 1)
                        )
                ));

        // Сброс assignedTo для истёкших тикетов
        List<Long> ticketIds = personalTickets.stream()
                .map(Ticket::getId)
                .toList();
        ticketRepository.resetAssignment(ticketIds);

        // Публикуем событие
        eventPublisher.publishEvent(new SubtractTicketCountEvent().setSubtractMap(subtractMap));
    }

    private String getTicketTypeKey(TicketType ticketType) {

        return ticketType == TicketType.SUPPORT ? SUPPORT_TYPE : COMPLAINT_TYPE;
    }
}
