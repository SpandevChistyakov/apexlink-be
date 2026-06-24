package com.spandev.dating.ws.iface.ticket;

import com.spandev.dating.events.ticket.TicketEvent;

public interface ComplaintNotification {

    void sendNewComplaintNotificationCnt(TicketEvent event);
}
