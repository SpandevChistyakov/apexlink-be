package com.spandev.dating.ws.impl.ticket;

import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.ws.iface.ticket.ComplaintNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintNotificationImpl implements ComplaintNotification {

    private final SimpMessagingTemplate messagingTemplate;

    private final TicketRepository ticketRepository;

    private static final String PENDING_TICKETS_CNT = "/notificationTopic/moderation/pendingTicketsCnt";

    @Override
    public void sendNewTicketNotificationCnt(TicketEvent event) {

        if (event.getComplaintsCnt() == 0) {

            int count = ticketRepository.findComplaintsCnt(DeletionReason.USER_REQUEST);
            event.setComplaintsCnt(count);
        }

//        if (event.getSupportCnt() == 0) {

            int count = ticketRepository.findSupportCnt();
            event.setSupportCnt(count);
//        }

        log.debug("""
                
                Sending new tickets count
                Complaints: {},
                Support: {}
                """, event.getComplaintsCnt(), event.getSupportCnt());
        messagingTemplate.convertAndSend(PENDING_TICKETS_CNT, event);
    }
}
