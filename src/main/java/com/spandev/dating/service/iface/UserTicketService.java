package com.spandev.dating.service.iface;

import com.spandev.dating.dto.DataContainer;
import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.CloseTicketDataDto;
import com.spandev.dating.dto.ticket.FullTicketDataForUser;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.dto.ticket.UserTicketDto;
import com.spandev.dating.entity.User;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

public interface UserTicketService {

    DataContainer<UserTicketDto> fetchTickets(User currentUser, UserTicketDto ticketDto, Pageable pageable);

    ServerResponse<FullTicketDataForUser> fetchTicketMessages(User currentUser, UUID ticketUuidId);

    ServerResponse<Void> resetTicketAssignment(UUID ticketUuid, User currentUser);

    ServerResponse<List<TicketMessageDto>> closeTicket(CloseTicketDataDto closeTicketDataDto, User currentUser);
}
