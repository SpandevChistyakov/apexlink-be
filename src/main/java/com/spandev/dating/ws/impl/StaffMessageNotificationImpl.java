package com.spandev.dating.ws.impl;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.enums.ticket.TicketStatus;
import com.spandev.dating.enums.ticket.TicketType;
import com.spandev.dating.events.ticket.AutoCloseTicketEvent;
import com.spandev.dating.events.ticket.PersonalTicketQueueEvent;
import com.spandev.dating.events.ticket.StaffMessageEvent;
import com.spandev.dating.events.ticket.SubtractTicketCountEvent;
import com.spandev.dating.repository.TicketRepository;
import com.spandev.dating.service.iface.UserService;
import com.spandev.dating.ws.dto.PersonalQueue;
import com.spandev.dating.ws.iface.ticket.StaffMessageNotification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static com.spandev.dating.constant.Constants.OFFLINE;
import static com.spandev.dating.constant.Constants.SUPPORT_TYPE;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffMessageNotificationImpl implements StaffMessageNotification {

    private final SimpMessagingTemplate messagingTemplate;

    private final TicketRepository ticketRepository;

    private final UserService userService;

    private static final String NEW_TICKET_MESSAGES_CNT = "/notificationTopic/user/%s/newTicketMessagesCnt";

    private static final String PERSONAL_QUEUE = "/notificationTopic/moderation/%s/personalQueue";

    @Override
    public void sendNewTicketMessagesCnt(StaffMessageEvent event) {

        send(event.getRecipientUuid(), event.getNewMessagesCnt());
    }

    @Override
    public void sendNewTicketMessagesCnt(AutoCloseTicketEvent event) {

        send(event.getRecipientUuid(), event.getNewMessagesCnt());
    }

    private void send(UUID recipientUuid, int msgCnt) {

        String userOnlineStatus = userService.getLastActive(recipientUuid);
        if (OFFLINE.equals(userOnlineStatus)) {

            return;
        }

        String topic = String.format(NEW_TICKET_MESSAGES_CNT, recipientUuid);
        messagingTemplate.convertAndSend(topic, msgCnt);
    }

    @Override
    @Transactional(readOnly = true)
    public void sendNewPersonalQueueCnt(PersonalTicketQueueEvent event) {

        User staffUser = event.getStaffUser();

        List<Ticket> tickets = ticketRepository.countPersonalQueueTickets(staffUser.getUuidId(), TicketStatus.IN_PROGRESS);
        int complaintsCnt = Math.toIntExact(tickets.stream().filter(e -> e.getTicketType().equals(TicketType.COMPLAINT)).count());
        int supportCnt = Math.toIntExact(tickets.stream().filter(e -> e.getTicketType().equals(TicketType.SUPPORT)).count());

        PersonalQueue queue = new PersonalQueue()
                .setSupportCount(supportCnt)
                .setComplaintsCount(complaintsCnt);

        String topic = String.format(PERSONAL_QUEUE, event.getStaffUser().getUuidId());
        messagingTemplate.convertAndSend(topic, queue);
    }

    @Override
    public void sendSubtractedPersonalQueueCnt(SubtractTicketCountEvent event) {

        for (Map.Entry<UUID, Map<String, Integer>> entry : event.getSubtractMap().entrySet()) {

            PersonalQueue queue = new PersonalQueue();
            for (Map.Entry<String, Integer> innerEntry : entry.getValue().entrySet()) {

                if (Objects.equals(innerEntry.getKey(), SUPPORT_TYPE)) {

                    queue.setSubtractSupportCount(innerEntry.getValue());
                } else {

                    queue.setSubtractComplaintsCount(innerEntry.getValue());
                }
            }

            String topic = String.format(PERSONAL_QUEUE, entry.getKey());
            messagingTemplate.convertAndSend(topic, queue);
        }
    }
}
