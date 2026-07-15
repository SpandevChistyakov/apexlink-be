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

    private static final String PENDING_COMPLAINTS_CNT = "/notificationTopic/moderation/pendingComplaintsCnt";

    @Override
    public void sendNewComplaintNotificationCnt(TicketEvent event) {

        if(event.getCount() == 0){

            int count = ticketRepository.findComplaintsCnt(DeletionReason.USER_REQUEST);
            event.setCount(count);
        }


        log.debug("Отправка нового количества ожидающих жалоб: {}", event.getCount());
        messagingTemplate.convertAndSend(PENDING_COMPLAINTS_CNT, event.getCount());
    }
}
