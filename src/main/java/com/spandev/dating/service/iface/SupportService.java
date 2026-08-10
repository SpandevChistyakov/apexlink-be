package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.ProcessTicketDto;
import com.spandev.dating.dto.ticket.SupportTicketsCountDto;
import com.spandev.dating.dto.ticket.TicketDto;
import com.spandev.dating.entity.User;

public interface SupportService {

    void registerRequest(TicketDto ticketDto, User currentUser);

    ServerResponse<SupportTicketsCountDto> getSupportTicketsCnt(User currentUser);

    ServerResponse<ProcessTicketDto> getTicketToProcess(User currentUser, boolean personalQueue);
}
