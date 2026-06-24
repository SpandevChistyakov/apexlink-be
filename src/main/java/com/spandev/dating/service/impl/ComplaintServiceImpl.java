package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.TicketDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.ComplaintTicket;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.entity.ticket.TicketMessage;
import com.spandev.dating.enums.ticket.TicketType;
import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.ComplaintService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@Slf4j
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final UserRepository userRepository;

    private final TicketRepository ticketRepository;

    private final TicketMessageRepository messageRepository;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void registerComplaint(TicketDto ticketDto, User currentUser) {

        validateQueryData(ticketDto, currentUser);

        Ticket ticket = createTicket(ticketDto, currentUser);
        ticketRepository.save(ticket);

        if (ticketDto.getMessage() != null && !ticketDto.getMessage().isBlank()) {

            TicketMessage message = createTicketMessage(ticketDto, ticket, currentUser);
            messageRepository.save(message);
        }

        eventPublisher.publishEvent(new TicketEvent(ticketDto));
    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<Integer> getComplaintsCnt() {

        int complaintsCnt = ticketRepository.findComplaintsCnt(Instant.now().minus(30, ChronoUnit.MINUTES));
        log.info("Нашёл {} жалоб", complaintsCnt);

        return new ServerResponse<Integer>().setPayload(complaintsCnt);
    }

    private Ticket createTicket(TicketDto ticketDto, User currentUser) {

        User reportedUser = userRepository.findByUuidId(ticketDto.getReportedUser()).orElseThrow(UserNotFoundException::new);

        return new ComplaintTicket()
                .setReportedUser(reportedUser)
                .setReportedContentType(ticketDto.getReportedContentType())
                .setReportedContentId(ticketDto.getReportedContentId())
                .setTicketType(TicketType.COMPLAINT)
                .setCreatedBy(currentUser)
                .setCategory(ticketDto.getCategory());
    }

    private TicketMessage createTicketMessage(TicketDto ticketDto, Ticket ticket, User currentUser) {

        return new TicketMessage()
                .setTicket(ticket)
                .setSender(currentUser)
                .setMessage(ticketDto.getMessage());
    }

    private void validateQueryData(TicketDto ticketDto, User currentUser) {

        checkUser(ticketDto, currentUser);
        // 9999 -> другое
        if (ticketDto.getCategory() == 9999 && (ticketDto.getMessage() == null || ticketDto.getMessage().isBlank())) {

            log.error("Сообщение не может быть пустым");
            throw new IllegalStateException();
        }
    }

    private void checkUser(TicketDto ticketDto, User currentUser) {

        boolean createdByConflict = !ticketDto.getCreatedBy().equals(currentUser.getUuidId());
        boolean selfReport = ticketDto.getReportedUser().equals(currentUser.getUuidId());

        if (createdByConflict || selfReport) {

            log.error("Ошибка! Попытка регистрации жалобы от имени другого пользователя или жалоба на себя");
            log.error("ticketDto.getCreatedBy() -> {}, currentUser.getUuidId() -> {}",
                    ticketDto.getCreatedBy(), currentUser.getUuidId());
            throw new IllegalStateException();
        }
    }
}
