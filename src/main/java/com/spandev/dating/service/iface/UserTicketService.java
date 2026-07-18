package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.CloseTicketDataDto;
import com.spandev.dating.dto.ticket.FullTicketDataForUser;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.dto.ticket.UserTicketDto;
import com.spandev.dating.entity.User;

import java.util.List;
import java.util.UUID;

public interface UserTicketService {

    ServerResponse<List<UserTicketDto>> fetchTickets(User currentUser, UserTicketDto ticketDto);

    ServerResponse<FullTicketDataForUser> fetchTicketMessages(User currentUser, UUID ticketUuidId);

    ServerResponse<Void> resetTicketAssignment(UUID ticketUuid, User currentUser);

    ServerResponse<List<TicketMessageDto>> closeTicket(CloseTicketDataDto closeTicketDataDto, User currentUser);
}
