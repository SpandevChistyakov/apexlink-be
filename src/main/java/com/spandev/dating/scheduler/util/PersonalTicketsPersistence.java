package com.spandev.dating.scheduler.util;

import com.spandev.dating.entity.ticket.Ticket;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class PersonalTicketsPersistence {

    private final TicketRepository ticketRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void updatePersonalQueue(int personalQueueTtl) {

        log.debug("Запущен процесс обнуления персональных очередей жалоб");
        Instant timePoint = Instant.now().minus(personalQueueTtl, ChronoUnit.SECONDS);
        List<Ticket> personalTickets = ticketRepository.findAllExpiredInPersonalQueue(timePoint);

        if (!personalTickets.isEmpty()) {

            Map<UUID, Integer> subtractMap = new HashMap<>();
            for (Ticket t : personalTickets) {

                if (t.getAssignedTo() != null) {

                    UUID key = t.getAssignedTo().getUuidId();
                    subtractMap.merge(key, 1, Integer::sum);
                }

            }

            List<Long> ticketIds = personalTickets.stream().map(Ticket::getId).toList();
            ticketRepository.resetAssignment(ticketIds);
            eventPublisher.publishEvent(new SubtractTicketCountEvent().setSubtractMap(subtractMap));
        }
    }
}
