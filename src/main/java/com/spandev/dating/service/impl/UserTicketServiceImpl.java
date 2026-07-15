package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.FullTicketDataForUser;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.dto.ticket.UserTicketDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.enums.ticket.TicketStatus;
import com.spandev.dating.exception.ticket.AccessDeniedException;
import com.spandev.dating.mapper.UserTicketMapper;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.service.iface.TicketMessageService;
import com.spandev.dating.service.iface.UserTicketService;
import com.spandev.dating.service.util.Status;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserTicketServiceImpl implements UserTicketService {

    private final TicketRepository ticketRepository;

    private final UserTicketMapper ticketMapper;

    private final TicketMessageService messageService;

    private final TicketMessageRepository messageRepository;

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<List<UserTicketDto>> fetchTickets(User currentUser, UserTicketDto ticketDto) {

        log.debug("About to get all user tickets");
        checkAccessGranted(currentUser, ticketDto);

        List<UserTicketDto> dtoList = new ArrayList<>();
        List<Ticket> ticketList = ticketRepository.findAllByCreatedByUuidId(ticketDto.getCreatedBy());

        log.debug("Got all user tickets data from DB. List size: {}", ticketList.size());

        List<Long> ticketIds = ticketList.stream().map(Ticket::getId).toList();
        Map<Long, Integer> unreadCntMap = getUnreadCountsByTicketIds(ticketIds, currentUser);
        for (Ticket ticket : ticketList) {

            UserTicketDto dto = ticketMapper.toDto(ticket);
            int unreadMessages = Math.toIntExact(unreadCntMap.get(ticket.getId()) != null ? unreadCntMap.get(ticket.getId()) : 0L);
            dto.setUnreadMessagesCnt(unreadMessages);
            dtoList.add(dto);
        }

        log.debug("Tickets mapped to DTO successfully");

        return new ServerResponse<List<UserTicketDto>>().setStatus(Status.SUCCESS).setPayload(dtoList);
    }

    private void checkAccessGranted(User currentUser, UserTicketDto ticketDto) {

        if (!currentUser.getUuidId().equals(ticketDto.getCreatedBy())) {

            log.warn("""
                            Attempt to get another user ticket data.
                            Ticket createdBy UUID: {},
                            Current user UUID: {}
                            """,
                    ticketDto.getCreatedBy(), currentUser.getUuidId());
            throw new AccessDeniedException("Attempt to access tickets belonging to another user");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<FullTicketDataForUser> fetchTicketMessages(User currentUser, UUID ticketUuidId) {

        log.debug("About to get all ticket messages");
        Ticket ticket = ticketRepository.findByUuidId(ticketUuidId).orElseThrow();

        if (!ticket.getCreatedBy().getUuidId().equals(currentUser.getUuidId())) {

            log.warn("""
                            Attempt to get another user ticket messages.
                            Ticket createdBy UUID: {},
                            Current user UUID: {}
                            """,
                    ticket.getCreatedBy().getUuidId(), currentUser.getUuidId());
            throw new AccessDeniedException("Attempt to access ticket messages belonging to another user");
        }

        UserTicketDto ticketDto = ticketMapper.toDto(ticket);
        List<TicketMessageDto> resList = messageService.buildDtoList(ticketUuidId, currentUser);

        FullTicketDataForUser ticketData = new FullTicketDataForUser()
                .setTicketDto(ticketDto)
                .setMessageList(resList);

        return new ServerResponse<FullTicketDataForUser>().setPayload(ticketData).setStatus(Status.SUCCESS);
    }

    /**
     * Если пользователь оставляет сообщение, то тикет переводится
     * в статус IN_PROGRESS. Т.е. если пользователь пишет в то время,
     * когда тикет открыт у сотрудника в интерфейсе (PROCESSING),
     * то тикет будет переведён в IN_PROGRESS. В этом случае ничего
     * не делаем - тикет переводится в персональную очередь сотрудника.
     * IN_PROGRESS + наличие данных о назначенном сотруднике означает,
     * что тикет в персональной очереди. Если ответ от сотрудника не
     * последует в течение времени app.personal-queue-ttl, то тикет
     * переводится в общую очередь
     */
    @Override
    @Transactional
    public ServerResponse<Void> resetTicketAssignment(UUID ticketUuid, User currentUser) {

        Ticket ticket = ticketRepository.findByUuidId(ticketUuid).orElseThrow();

        if (TicketStatus.PROCESSING.equals(ticket.getTicketStatus())) {

            ticket
                    .setTicketStatus(TicketStatus.IN_PROGRESS)
                    .setAssignedTo(null)
                    .setLockedBy(null)
                    .setLockedAt(null);
        }

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

    public Map<Long, Integer> getUnreadCountsByTicketIds(List<Long> ticketIds, User currentUser) {

        if (ticketIds == null || ticketIds.isEmpty()) {
            return new HashMap<>();
        }

        UUID userUuid = currentUser.getUuidId();
        List<Object[]> results = messageRepository.countUnreadMessagesByTicketIds(ticketIds, userUuid);

        return results.stream()
                .collect(Collectors.toMap(
                        result -> (Long) result[0],
                        result -> Math.toIntExact((Long) result[1])
                ));
    }
}
