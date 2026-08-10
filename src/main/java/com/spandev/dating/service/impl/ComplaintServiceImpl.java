package com.spandev.dating.service.impl;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.*;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.ComplaintTicket;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.entity.ticket.TicketMessage;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.ticket.*;
import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.exception.user.UserNotFoundException;
import com.spandev.dating.mapper.TicketMessagesMapper;
import com.spandev.dating.model.UserPhotoUrl;
import com.spandev.dating.repository.TicketMessageRepository;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.repository.UserRepository;
import com.spandev.dating.service.iface.ComplaintService;
import com.spandev.dating.service.iface.UrlProviderService;
import com.spandev.dating.service.util.Status;
import com.spandev.dating.service.util.UserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.PROFILE;

@Service
@Slf4j
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final UserRepository userRepository;

    private final TicketRepository ticketRepository;

    private final TicketMessageRepository messageRepository;

    private final UserUtil userUtil;

    private final UrlProviderService urlProviderService;

    private final TicketMessagesMapper messagesMapper;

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

        eventPublisher.publishEvent(new TicketEvent());
    }

    @Override
    @Transactional(readOnly = true)
    public ServerResponse<ComplaintsCountDto> getComplaintsCnt(User currentUser) {

        int commonQueueCnt = ticketRepository.findComplaintsCnt(DeletionReason.USER_REQUEST);
        int personalQueueCnt = ticketRepository.findPersonalQueueCnt(currentUser.getUuidId(), TicketType.COMPLAINT);

        log.debug("""
                        
                        User UUID: {},
                        complaints found: {},
                        common queue: {},
                        personal queue: {}
                        """,
                currentUser.getUuidId(), commonQueueCnt + personalQueueCnt, commonQueueCnt, personalQueueCnt);

        ComplaintsCountDto dto = new ComplaintsCountDto()
                .setCommonQueue(commonQueueCnt)
                .setPersonalQueue(personalQueueCnt);

        return new ServerResponse<ComplaintsCountDto>().setPayload(dto);
    }

    @Override
    @Transactional
    public ServerResponse<ProcessTicketDto> getComplaintToProcess(User currentUser, boolean personalQueue) {

        Optional<Ticket> optTicket;
        optTicket = personalQueue ?
                ticketRepository.findNextToProcessInPersonalQueue(currentUser.getId(), TicketType.COMPLAINT.getId()) :
                ticketRepository.findNextComplaintToProcess(DeletionReason.USER_REQUEST.getId());

        if (optTicket.isPresent()) {

            Ticket ticket = optTicket.get();

            if (!(ticket instanceof ComplaintTicket complaintTicket)) {

                log.error("Unexpected ticket type: {}", ticket.getClass().getSimpleName());
                return new ServerResponse<ProcessTicketDto>()
                        .setPayload(null)
                        .setStatus(Status.UNEXPECTED_TICKET_TYPE);
            }

            User reportedUser = complaintTicket.getReportedUser();
            UserProfileDto profileDto = userUtil.getUserProfileDto(reportedUser.getUuidId(), currentUser);

            if (profileDto == null) {

                log.error("Failed to get profile for user {}", reportedUser.getUuidId());
                return new ServerResponse<ProcessTicketDto>().setPayload(null).setStatus(Status.USER_NOT_FOUND);
            }

            sanitizeData(profileDto);
            Instant lockedAt = Instant.now();
            updateTicket(complaintTicket, currentUser, lockedAt);

            GuiltyUserData userData = buildUserData(profileDto, reportedUser, currentUser, complaintTicket, lockedAt);
            List<TicketMessageDto> messageList = fetchMessages(complaintTicket);

            if (!personalQueue) {

                eventPublisher.publishEvent(new TicketEvent());
            }


            return new ServerResponse<ProcessTicketDto>()
                    .setPayload(
                            new ProcessTicketDto()
                                    .setUserData(userData)
                                    .setTicketUuid(complaintTicket.getUuidId())
                                    .setMessageList(messageList)
                    )
                    .setStatus(Status.SUCCESS);
        }

        return new ServerResponse<ProcessTicketDto>().setPayload(null).setStatus(Status.SUCCESS);
    }

    private GuiltyUserData buildUserData(
            UserProfileDto profileDto,
            User reportedUser,
            User currentUser,
            ComplaintTicket complaintTicket,
            Instant lockedAt) {

        ServerResponse<UserPhotoUrl> res =
                urlProviderService.getUserPhotoUrls(reportedUser.getUuidId(), currentUser, "desktop").getBody();
        UserPhotoUrl urls = res != null ? res.getPayload() : null;
        String category = getCategory(complaintTicket);

        Long reportedContentId = null;
        if (ReportedContentType.PHOTO.equals(complaintTicket.getReportedContentType())) {

            reportedContentId = complaintTicket.getReportedContentId();
        }

        return new GuiltyUserData()
                .setUser(profileDto)
                .setPhotos(urls)
                .setComplaintType(complaintTicket.getReportedContentType().getName())
                .setCategory(category)
                .setReportedContentId(reportedContentId)
                .setLockedAt(lockedAt.getEpochSecond());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasActiveProfileComplaint(UUID userUuid) {

        if (userUuid == null) {

            throw new IllegalArgumentException("User UUID cannot be null");
        }

        return ticketRepository.hasActiveProfileComplaint(userUuid);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasActivePhotoComplaint(Long photoId) {

        if (photoId == null) {

            throw new IllegalArgumentException("Photo ID cannot be null");
        }

        return ticketRepository.hasActivePhotoComplaint(photoId);
    }

    private String getCategory(ComplaintTicket ticket) {

        if (PROFILE.equals(ticket.getReportedContentType().getName())) {

            return ProfileComplaintType.fromId(ticket.getCategory()).getName();
        }

        return PhotoComplaintType.fromId(ticket.getCategory()).getName();
    }

    private List<TicketMessageDto> fetchMessages(ComplaintTicket complaintTicket) {

        List<TicketMessageDto> dtoList = new ArrayList<>();
        List<TicketMessage> messageList = messageRepository.findByTicketOrderByCreatedAtAsc(complaintTicket.getId());
        for (TicketMessage msg : messageList) {

            TicketMessageDto dto = messagesMapper.toDto(msg);
            dto.setFromUser(msg.getSender().getUuidId().equals(complaintTicket.getCreatedBy().getUuidId()));
            dtoList.add(dto);
        }

        return dtoList;
    }

    private Ticket createTicket(TicketDto ticketDto, User currentUser) {

        User reportedUser = userRepository.findByUuidId(ticketDto.getReportedUser()).orElseThrow(UserNotFoundException::new);

        return new ComplaintTicket()
                .setReportedUser(reportedUser)
                .setReportedContentType(ticketDto.getReportedContentType())
                .setReportedContentId(ticketDto.getReportedContentId())
                .setTicketType(TicketType.COMPLAINT)
                .setCreatedBy(currentUser)
                .setUuidId(UUID.randomUUID())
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

        if (ReportedContentType.PHOTO.equals(ticketDto.getReportedContentType())) {

            if (ticketDto.getReportedContentId() == null) {

                log.error("Reported content ID cannot be NULL when reported content type is PHOTO");
                throw new IllegalArgumentException("Reported content ID cannot be NULL when reported content type is PHOTO");
            }

            PhotoComplaintType type = PhotoComplaintType.fromId(ticketDto.getCategory());
            if (type == null) {

                log.error("Unknown photo category id: {}", ticketDto.getCategory());
                throw new IllegalStateException("Unknown photo category");
            }
        }

        if (ReportedContentType.PROFILE.equals(ticketDto.getReportedContentType())) {

            ProfileComplaintType type = ProfileComplaintType.fromId(ticketDto.getCategory());
            if (type == null) {

                log.error("Unknown profile category id: {}", ticketDto.getCategory());
                throw new IllegalStateException("Unknown profile category");
            }
        }

        // 9999 -> другое
        if (ticketDto.getCategory() == 9999 && (ticketDto.getMessage() == null || ticketDto.getMessage().isBlank())) {

            log.error("Message cannot be empty for category OTHER");
            throw new IllegalStateException("Message cannot be empty for category OTHER");
        }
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

    private void checkUser(TicketDto ticketDto, User currentUser) {

        boolean createdByConflict = !ticketDto.getCreatedBy().equals(currentUser.getUuidId());
        boolean selfReport = ticketDto.getReportedUser().equals(currentUser.getUuidId());

        if (createdByConflict || selfReport) {

            log.error("Attempt to register complaint on behalf of another user or self-report");
            log.error("ticketDto.getCreatedBy() -> {}, currentUser.getUuidId() -> {}",
                    ticketDto.getCreatedBy(), currentUser.getUuidId());
            throw new IllegalStateException();
        }
    }
}
