package com.spandev.dating.service.iface;

import com.spandev.dating.dto.ServerResponse;
import com.spandev.dating.dto.ticket.GuiltyUserData;
import com.spandev.dating.dto.ticket.TicketDto;
import com.spandev.dating.dto.user.UserProfileDto;
import com.spandev.dating.entity.User;

public interface ComplaintService {

    void registerComplaint(TicketDto ticketDto, User currentUser);

    ServerResponse<Integer> getComplaintsCnt();

    ServerResponse<GuiltyUserData> getComplaintToProcess(User currentUser);
}
