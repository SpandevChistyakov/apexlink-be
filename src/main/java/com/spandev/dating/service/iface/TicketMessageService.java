package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.notifications.StaffMessagesDto;
import com.spandev.dating.dto.ticket.TicketMessageDto;
import com.spandev.dating.entity.User;

import java.util.List;
import java.util.UUID;

public interface TicketMessageService {

    ServerResponse<List<TicketMessageDto>> registerMessage(TicketMessageDto messageDto, User currentUser);

    List<TicketMessageDto> buildDtoList(UUID ticketUuidId, User currentUser);

    ServerResponse<StaffMessagesDto> getStaffMessagesDto(User currentUser);

    ServerResponse<Void> resetTicketMessagesCnt(UUID ticketUuid, User currentUser);
}
