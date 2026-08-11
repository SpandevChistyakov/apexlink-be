package com.spandev.dating.scheduler;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.entity.ticket.TicketMessage;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.ticket.TicketStatus;
import com.spandev.dating.events.ticket.AutoCloseTicketEvent;
import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.scheduler.util.PersonalTicketsPersistence;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class TicketsScheduler {

    private final TicketRepository ticketRepository;

    private final TicketMessageRepository messageRepository;

    private final UserRepository userRepository;

    private final PersonalTicketsPersistence persistenceHelper;

    private final ApplicationEventPublisher eventPublisher;

    @Value("${app.personal-queue-ttl}")
    private int personalQueueTtl;

    @Transactional
    @Scheduled(fixedDelay = 30_000)
    public void updateTicketsCntForStaffUsers() {

        log.debug("Запущен процесс обновления количества обращений");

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

    /**
     * Если тикет находится в статусе WAITING_FOR_USER более 72 часов, он автоматически закрывается
     * пользователю отправляется уведомление о закрытии тикета
     */
    @Transactional
    @Scheduled(fixedDelay = 7200_000) // раз в 2 часа
    public void closeExpiredTickets() {

        log.debug("About to close expired tickets");

        Instant timePoint = Instant.now().minus(Duration.ofHours(72));
        List<Ticket> ticketList = ticketRepository.findAllExpired(timePoint, TicketStatus.WAITING_FOR_USER);
        log.debug("{} expired tickets found", ticketList.size());

        User superAdmin = userRepository.findById(1L).orElseThrow();
        String message = "От вас не было ответа более 72 часов. Тикет закрыт. Если вопрос ещё актуален, создайте новое обращение";

        for (Ticket ticket : ticketList) {

            // Проверяем, что тикет все еще в статусе WAITING_FOR_USER (на случай race condition)
            if (!Objects.equals(TicketStatus.WAITING_FOR_USER, ticket.getTicketStatus())) {

                log.warn("Ticket {} is no longer in WAITING_FOR_USER status. Skipping.", ticket.getId());
                continue;
            }

            ticket
                    .setTicketStatus(TicketStatus.CLOSED)
                    .setClosedAt(Instant.now());

            messageRepository.save(
                    new TicketMessage()
                            .setTicket(ticket)
                            .setSender(superAdmin)
                            .setMessage(message)
                            .setChecked(false)
            );

            UUID recipientUuid = ticket.getCreatedBy().getUuidId();
            eventPublisher.publishEvent(
                    new AutoCloseTicketEvent().setRecipientUuid(recipientUuid)
            );
        }
    }
}
