package com.spandev.dating.ws.impl.ticket;

import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.RestrictionType;
import com.spandev.dating.events.ticket.TicketEvent;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.ws.dto.PendingComplaintsCountPayload;
import com.spandev.dating.ws.iface.ticket.ComplaintNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class ComplaintNotificationImpl implements ComplaintNotification {

    private final SimpMessagingTemplate messagingTemplate;

    private final TicketRepository ticketRepository;

    private static final String PENDING_COMPLAINTS_CNT = "/notificationTopic/moderation/pendingComplaintsCnt";

    @Override
    public void sendNewComplaintNotificationCnt(TicketEvent event) {

        Instant timePoint = Instant.now().minus(30, ChronoUnit.MINUTES);
        int count = ticketRepository.findComplaintsCnt(timePoint, DeletionReason.USER_REQUEST);
        PendingComplaintsCountPayload payload = new PendingComplaintsCountPayload().setCount(count);

        log.debug("Отправка нового количества ожидающих жалоб: {}", count);
        messagingTemplate.convertAndSend(PENDING_COMPLAINTS_CNT, payload);
    }
}
