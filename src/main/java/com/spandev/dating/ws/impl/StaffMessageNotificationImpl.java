package com.spandev.dating.ws.impl;

import com.spandev.dating.entity.User;
import com.spandev.dating.enums.ticket.TicketStatus;
import com.spandev.dating.events.ticket.PersonalTicketQueueEvent;
import com.spandev.dating.events.ticket.StaffMessageEvent;
import com.spandev.dating.events.ticket.SubtractTicketCountEvent;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.ws.dto.PersonalQueue;
import com.spandev.dating.ws.iface.ticket.StaffMessageNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffMessageNotificationImpl implements StaffMessageNotification {

    private final SimpMessagingTemplate messagingTemplate;

    private final TicketRepository ticketRepository;

    private static final String NEW_TICKET_MESSAGES_CNT = "/notificationTopic/user/%s/newTicketMessagesCnt";

    private static final String PERSONAL_QUEUE = "/notificationTopic/moderation/%s/personalQueue";

    @Override
    public void sendNewTicketMessagesCnt(StaffMessageEvent event) {

        String topic = String.format(NEW_TICKET_MESSAGES_CNT, event.getRecipientUuid());
        messagingTemplate.convertAndSend(topic, event.getNewMessagesCnt());
    }

    @Override
    @Transactional(readOnly = true)
    public void sendNewPersonalQueueCnt(PersonalTicketQueueEvent event) {

        User staffUser = event.getStaffUser();

        int cnt = ticketRepository.countPersonalQueueTickets(staffUser.getUuidId(), TicketStatus.IN_PROGRESS);
        event.setPersonalTicketCnt(cnt);

        PersonalQueue queue = new PersonalQueue().setComplaintsCount(event.getPersonalTicketCnt());

        String topic = String.format(PERSONAL_QUEUE, event.getStaffUser().getUuidId());
        messagingTemplate.convertAndSend(topic, queue);
    }

    @Override
    public void sendSubtractedPersonalQueueCnt(SubtractTicketCountEvent event) {

        for (Map.Entry<UUID, Integer> entry : event.getSubtractMap().entrySet()) {

            PersonalQueue queue = new PersonalQueue().setSubtractComplaintsCount(entry.getValue());

            String topic = String.format(PERSONAL_QUEUE, entry.getKey());
            messagingTemplate.convertAndSend(topic, queue);
        }
    }
}
