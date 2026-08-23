package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.ComplaintsCountDto;
import com.spandev.dating.dto.ticket.ProcessTicketDto;
import com.spandev.dating.dto.ticket.TicketDto;
import com.spandev.dating.entity.User;

import java.util.UUID;

public interface ComplaintService {

    void registerComplaint(TicketDto ticketDto, User currentUser);

    ServerResponse<ComplaintsCountDto> getComplaintsCnt(User currentUser);

    ServerResponse<ProcessTicketDto> getComplaintToProcess(User currentUser, boolean personalQueue);

    boolean hasActiveProfileComplaint(UUID userUuid);

    boolean hasActivePhotoComplaint(Long photoId);

    boolean hasActiveMessageComplaint(UUID clientMsgId);
}
