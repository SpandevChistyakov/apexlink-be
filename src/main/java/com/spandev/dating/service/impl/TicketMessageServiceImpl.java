package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.entity.ticket.TicketMessage;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.exception.ticket.AccessDeniedException;
import com.spandev.dating.mapper.TicketMessagesMapper;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.service.iface.TicketMessageService;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.TicketMessagePersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TicketMessageServiceImpl implements TicketMessageService {

    private final TicketRepository ticketRepository;

    private final TicketMessageRepository messageRepository;

    private final TicketMessagesMapper messagesMapper;

    private final TicketMessagePersistenceService persistenceService;

    @Override
    @Transactional
    public ServerResponse<List<TicketMessageDto>> registerMessage(TicketMessageDto messageDto, User currentUser) {

        log.debug("""
                        About to submit message.
                        CurrentUser role: {}
                        """,
                currentUser.getAccessType().toString()
        );
        Ticket ticket = ticketRepository.findByUuidId(messageDto.getTicketUuid()).orElseThrow();

//        if (!(ticket instanceof ComplaintTicket) && !(ticket instanceof SupportTicket)) {
//
//            log.error("Unknown type of ticket. Ticket ID: {}", ticket.getId());
//            throw new IllegalArgumentException("Ticket must be ComplaintTicket or SupportTicket");
//        }

        checkPermission(ticket, currentUser);

        TicketMessage message = buildTicketMessage(messageDto, currentUser, ticket);
        persistenceService.saveMessage(message);
        List<TicketMessage> messageList = messageRepository.findByTicketOrderByCreatedAtAsc(ticket.getId());

        List<TicketMessageDto> dtoList = buildDtoList(messageList, ticket);

        return new ServerResponse<List<TicketMessageDto>>().setPayload(dtoList).setStatus(Status.SUCCESS);
    }

    private void checkPermission(Ticket ticket, User currentUser) {

        if (AccessType.APP_USER.equals(currentUser.getAccessType())) {

            if (!ticket.getCreatedBy().getUuidId().equals(currentUser.getUuidId())) {

                log.warn("""
                                Attempt to submit message to ticket belonging to another user.
                                Ticket author Uuid: {},
                                CurrentUser role: {},
                                CurrentUser Uuid: {}
                                """,
                        ticket.getCreatedBy().getUuidId(),
                        currentUser.getAccessType().toString(),
                        currentUser.getUuidId()
                );
                throw new AccessDeniedException("Attempt to submit message to ticket belonging to another user");
            }
        }
    }

    private TicketMessage buildTicketMessage(TicketMessageDto messageDto, User currentUser, Ticket ticket) {

        return new TicketMessage()
                .setTicket(ticket)
                .setSender(currentUser)
                .setMessage(messageDto.getMessage())
                .setCreatedAt(Instant.now());
    }

    private List<TicketMessageDto> buildDtoList(List<TicketMessage> messageList, Ticket ticket) {

        log.debug("About to map messages to dtoList");
        List<TicketMessageDto> dtoList = new ArrayList<>();
        for (TicketMessage msg : messageList) {

            TicketMessageDto dto = messagesMapper.toDto(msg);
            dto.setFromUser(msg.getSender().getUuidId().equals(ticket.getCreatedBy().getUuidId()));
            dtoList.add(dto);
        }

        log.info("""
                        Messages list mapped successfully.
                        List size: {}
                        """,
                dtoList.size()
        );

        return dtoList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<TicketMessageDto> buildDtoList(UUID ticketUuidId, User createdBy) {

        log.debug("About to map messages to dtoMessageList");
        List<TicketMessageDto> resList = new ArrayList<>();
        List<TicketMessage> messageList =
                messageRepository.findByTicketIdCheckingAuthor(ticketUuidId, createdBy.getUuidId());
        if (!messageList.isEmpty()) {

            for (TicketMessage msg : messageList) {

                TicketMessageDto msgDto = messagesMapper.toDto(msg);
                msgDto.setFromUser(msg.getSender().getUuidId().equals(createdBy.getUuidId()));
                resList.add(msgDto);
            }
        }

        log.info("""
                        Messages dtoList mapped successfully.
                        List size: {}
                        """,
                resList.size()
        );

        return resList;
    }

}
