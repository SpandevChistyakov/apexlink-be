package com.spandev.dating.events.ticket;

import com.spandev.dating.dto.ticket.TicketDto;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class TicketEvent {

    private TicketDto messageData;

    private int supportCnt;

    private int complaintsCnt;
}
