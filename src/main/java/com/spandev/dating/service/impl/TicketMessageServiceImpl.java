package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.notifications.StaffMessagesDto;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.entity.ticket.TicketMessage;
import com.spandev.dating.enums.AccessType;
import com.spandev.dating.enums.ticket.TicketStatus;
import com.spandev.dating.events.ticket.PersonalTicketQueueEvent;
import com.spandev.dating.events.ticket.StaffMessageEvent;
import com.spandev.dating.exception.ticket.AccessDeniedException;
import com.spandev.dating.mapper.TicketMessagesMapper;
import com.spandev.dating.model.RecoveryStatusCache;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.service.iface.NotificationCacheService;
import com.spandev.dating.service.iface.TicketMessageService;
import com.spandev.dating.service.util.CacheUtil;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.TicketMessagePersistenceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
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

    private final NotificationCacheService cacheService;

    private final RecoveryStatusCache recoveryStatusCache;

    private final CacheUtil cacheUtil;

    private final ApplicationEventPublisher eventPublisher;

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

        checkPermission(ticket, currentUser);

        if (!TicketStatus.CLOSED.equals(ticket.getTicketStatus())) {

            TicketMessage message = buildTicketMessage(messageDto, currentUser, ticket);
            persistenceService.saveMessage(message);
        }

        List<TicketMessage> messageList = messageRepository.findByTicketOrderByCreatedAtAsc(ticket.getId());
        if (TicketStatus.CLOSED.equals(ticket.getTicketStatus()) && AccessType.APP_USER.equals(currentUser.getAccessType())) {

            messageList.forEach(e -> e.setChecked(true));
        }

        // не проверяю есть ли непрочитанные сообщения в случае, когда сообщение от пользователя в то время,
        // когда тикет уже закрыт. Операция очень редкая, просто отдаю все сообщения в ответе

        List<TicketMessageDto> dtoList = buildDtoList(messageList, ticket);
        publishEvent(currentUser, ticket);
        clearTicketMessagesCntCache(currentUser, ticket);
        updateTicket(ticket, currentUser);

        Status status = TicketStatus.CLOSED.equals(ticket.getTicketStatus()) ? Status.TICKET_CLOSED : Status.SUCCESS;

        return new ServerResponse<List<TicketMessageDto>>().setPayload(dtoList).setStatus(status);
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

    private void publishEvent(User currentUser, Ticket ticket) {

        // если это обычный пользователь, выходим
        if (AccessType.APP_USER.equals(currentUser.getAccessType())) return;

        UUID recipientUuid = ticket.getCreatedBy().getUuidId();
        int newMessages = messageRepository.findUnreadMessagesCntByTicketAuthor(recipientUuid);
        eventPublisher.publishEvent(
                new StaffMessageEvent()
                        .setNewMessagesCnt(newMessages)
                        .setRecipientUuid(recipientUuid)
        );
    }

    private void clearTicketMessagesCntCache(User currentUser, Ticket ticket) {

        // если это обычный пользователь, выходим
        if (AccessType.APP_USER.equals(currentUser.getAccessType())) return;

        // если это новое сообщение от сотрудника, то чистим кэш
        UUID recipientUuid = ticket.getCreatedBy().getUuidId();
        cacheUtil.evictTicketMessagesCntCache(recipientUuid);
    }

    private void updateTicket(Ticket ticket, User currentUser) {

        if (TicketStatus.CLOSED.equals(ticket.getTicketStatus())) return;

        // обновляем время updatedAt
        ticket.setUpdatedAt(Instant.now());

        boolean appUser = AccessType.APP_USER.equals(currentUser.getAccessType());
        boolean ticketAssigned = ticket.getAssignedTo() != null;

        // если ответ от пользователя
        if (appUser) {

            // если тикет НЕ в статусе PROCESSING (PROCESSING - прям сейчас в интерфейсе сотрудника)
            if (!TicketStatus.PROCESSING.equals(ticket.getTicketStatus())) {

                // переводим тикет в статус IN_PROGRESS
                ticket.setTicketStatus(TicketStatus.IN_PROGRESS);

                // если есть назначение на сотрудника
                if (ticketAssigned) {

                    // отправляем тикет в очередь назначенного сотрудника
                    eventPublisher.publishEvent(
                            new PersonalTicketQueueEvent()
                                    .setStaffUser(ticket.getAssignedTo())
                    );
                }
            }
        } else {

            // если это ответ сотрудника, то переводим тикет в статус WAITING_FOR_USER
            ticket.setTicketStatus(TicketStatus.WAITING_FOR_USER);
        }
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

    /**
     * Отдаёт на фронт количество непрочитанных сообщений
     * от модерации/поддержки и уведомлений системы
     */
    @Override
    public ServerResponse<StaffMessagesDto> getStaffMessagesDto(User currentUser) {

        StaffMessagesDto result = new StaffMessagesDto();
        try {

            boolean recoveryInProgress = recoveryStatusCache.getRecoveryStatus();
            if (recoveryInProgress) {

                result = cacheService.getDataFromDB(currentUser);
            } else {

                int newMessages = cacheService.getTicketMessagesCnt(currentUser);
                int newNotifications = cacheService.getNotificationsCnt(currentUser);

                result
                        .setNewMessagesCnt(newMessages)
                        .setNewNotificationsCnt(newNotifications);
            }

        } catch (Exception e) {

            result = cacheService.getDataFromDB(currentUser);

            return new ServerResponse<StaffMessagesDto>()
                    .setStatus(Status.SUCCESS)
                    .setPayload(result);
        }

        return new ServerResponse<StaffMessagesDto>()
                .setStatus(Status.SUCCESS)
                .setPayload(result);
    }


    /**
     * Отмечает прочитанными все сообщения тикета по ticketUuid
     */
    @Override
    @Transactional
    public ServerResponse<Void> resetTicketMessagesCnt(UUID ticketUuid, User currentUser) {

        messageRepository.resetTicketMessagesCnt(ticketUuid, currentUser.getUuidId());
        cacheUtil.evictTicketMessagesCntCache(currentUser.getUuidId());

        return new ServerResponse<Void>().setStatus(Status.SUCCESS);
    }

}
