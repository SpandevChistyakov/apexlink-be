package com.spandev.dating.ws.iface.ticket;

import com.spandev.dating.events.ticket.PersonalTicketQueueEvent;
import com.spandev.dating.events.ticket.StaffMessageEvent;
import com.spandev.dating.events.ticket.SubtractTicketCountEvent;

public interface StaffMessageNotification {

    void sendNewTicketMessagesCnt(StaffMessageEvent event);

    void sendNewPersonalQueueCnt(PersonalTicketQueueEvent event);

    void sendSubtractedPersonalQueueCnt(SubtractTicketCountEvent event);
}
