package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.*;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.SupportTicket;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.entity.ticket.TicketMessage;
import com.spandev.dating.enums.ticket.TicketStatus;
import com.spandev.dating.enums.ticket.TicketType;
import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.exception.support.SupportRequestAccessDeniedException;
import com.spandev.dating.exception.ticket.WrongTicketTypeException;
import com.spandev.dating.mapper.TicketMessagesMapper;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.service.iface.SupportService;
import com.spandev.dating.service.iface.UrlProviderService;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.UserUtil;
import com.spandev.dating.validator.iface.DataValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class SupportServiceImpl implements SupportService {

    private final DataValidator dataValidator;

    private final TicketRepository ticketRepository;

    private final TicketMessageRepository messageRepository;

    private final UserUtil userUtil;

    private final TicketMessagesMapper messagesMapper;

    private final UrlProviderService urlProviderService;

    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional
    public void registerRequest(TicketDto ticketDto, User currentUser) {

        validateData(ticketDto, currentUser);
        handleTicket(ticketDto, currentUser);

        eventPublisher.publishEvent(new TicketEvent());
    }

    @Override
    @Transactional
    public ServerResponse<ProcessTicketDto> getTicketToProcess(User currentUser, boolean personalQueue) {

        Optional<Ticket> optTicket;
        optTicket = personalQueue ?
                ticketRepository.findNextToProcessInPersonalQueue(currentUser.getId(), TicketType.SUPPORT.getId()) :
                ticketRepository.findNextSupportTicketToProcess();

        if (optTicket.isPresent()) {

            Ticket ticket = optTicket.get();

            if (!(ticket instanceof SupportTicket supportTicket)) {

                log.error("Unexpected ticket type: {}", ticket.getClass().getSimpleName());
                return new ServerResponse<ProcessTicketDto>()
                        .setPayload(null)
                        .setStatus(Status.UNEXPECTED_TICKET_TYPE);
            }

            User author = supportTicket.getCreatedBy();
            UserProfileDto profileDto = userUtil.getUserProfileDto(author.getUuidId(), currentUser);

            if (profileDto == null) {

                log.error("Failed to get profile for user {}", author.getUuidId());
                return new ServerResponse<ProcessTicketDto>().setPayload(null).setStatus(Status.USER_NOT_FOUND);
            }

            sanitizeData(profileDto);
            Instant lockedAt = Instant.now();
            updateTicket(supportTicket, currentUser, lockedAt);

            SupportTicketAuthorData userData = buildUserData(profileDto, author, currentUser, lockedAt);
            List<TicketMessageDto> messageList = fetchMessages(supportTicket);

            if (!personalQueue) {

                eventPublisher.publishEvent(new TicketEvent());
            }


            return new ServerResponse<ProcessTicketDto>()
                    .setPayload(
                            new ProcessTicketDto()
                                    .setAuthorData(userData)
                                    .setTicketUuid(supportTicket.getUuidId())
                                    .setMessageList(messageList)
                    )
                    .setStatus(Status.SUCCESS);
        }

        return new ServerResponse<ProcessTicketDto>().setPayload(null).setStatus(Status.SUCCESS);
    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<SupportTicketsCountDto> getSupportTicketsCnt(User currentUser) {

        int commonQueueCnt = ticketRepository.findSupportCnt();
        int personalQueueCnt = ticketRepository.findPersonalQueueCnt(currentUser.getUuidId(), TicketType.SUPPORT);

        log.debug("""
                        
                        User UUID: {},
                        support tickets found: {},
                        common queue: {},
                        personal queue: {}
                        """,
                currentUser.getUuidId(), commonQueueCnt + personalQueueCnt, commonQueueCnt, personalQueueCnt);

        SupportTicketsCountDto dto = new SupportTicketsCountDto()
                .setCommonQueue(commonQueueCnt)
                .setPersonalQueue(personalQueueCnt);

        return new ServerResponse<SupportTicketsCountDto>().setPayload(dto);
    }

    private void sanitizeData(UserProfileDto dto) {

        if (dto == null) {

            return;
        }

        dto
                .setBirthDate(null)
                .setEmail(null);
    }

    private void updateTicket(Ticket ticket, User currentUser, Instant lockedAt) {

        ticket
                .setTicketStatus(TicketStatus.PROCESSING)
                .setAssignedTo(currentUser)
                .setLockedAt(lockedAt)
                .setLockedBy(currentUser);
    }

    private SupportTicketAuthorData buildUserData(
            UserProfileDto profileDto,
            User author,
            User currentUser,
            Instant lockedAt) {

        ServerResponse<UserPhotoUrl> res =
                urlProviderService.getUserPhotoUrls(author.getUuidId(), currentUser, "desktop").getBody();
        UserPhotoUrl urls = res != null ? res.getPayload() : null;

        return new SupportTicketAuthorData()
                .setUser(profileDto)
                .setPhotos(urls)
                .setLockedAt(lockedAt.getEpochSecond());
    }

    private List<TicketMessageDto> fetchMessages(SupportTicket supportTicket) {

        List<TicketMessageDto> dtoList = new ArrayList<>();
        List<TicketMessage> messageList = messageRepository.findByTicketOrderByCreatedAtAsc(supportTicket.getId());
        for (TicketMessage msg : messageList) {

            TicketMessageDto dto = messagesMapper.toDto(msg);
            dto.setFromUser(msg.getSender().getUuidId().equals(supportTicket.getCreatedBy().getUuidId()));
            dtoList.add(dto);
        }

        return dtoList;
    }

    private void validateData(TicketDto ticketDto, User currentUser) {

        // 1. Проверяем тот ли пользователь создаёт обращение, который указан в DTO
        if (!Objects.equals(ticketDto.getCreatedBy(), currentUser.getUuidId())) {

            log.warn("""
                    
                    Attempt to create support request from other user.
                    CreatedBy UUID: {},
                    Current user UUID: {}
                    """, ticketDto.getCreatedBy(), currentUser.getUuidId());
            throw new SupportRequestAccessDeniedException("Attempt to create support request from other user");
        }

        // 2. Проверяем тип обращения. Должно быть SUPPORT
        if (!Objects.equals(TicketType.SUPPORT, ticketDto.getTicketType())) {

            log.warn("Ticket type must be SUPPORT");
            throw new WrongTicketTypeException("Ticket type must be SUPPORT");
        }

        // 3. Валидация текста обращения
        dataValidator.validateText(ticketDto.getMessage(), 1000);
    }

    private void handleTicket(TicketDto ticketDto, User currentUser) {

        Ticket ticket = saveTicket(currentUser);
        saveTicketMessage(ticketDto, currentUser, ticket);
    }

    private Ticket saveTicket(User currentUser) {

        UUID uuid = UUID.randomUUID();
        Ticket ticket = ticketRepository.save(
                new SupportTicket()
                        .setCreatedBy(currentUser)
                        .setTicketStatus(TicketStatus.OPEN)
                        .setTicketType(TicketType.SUPPORT)
                        .setCategory(9999) // пока так. Позже должны появиться категории и для поддержки
                        .setUuidId(uuid)
        );

        log.debug("Support request registered. UUID: {}", uuid);

        return ticket;
    }

    private void saveTicketMessage(TicketDto ticketDto, User currentUser, Ticket ticket) {

        messageRepository.save(
                new TicketMessage()
                        .setMessage(ticketDto.getMessage())
                        .setSender(currentUser)
                        .setTicket(ticket)
        );

        log.debug("Support request text saved");
    }
}
