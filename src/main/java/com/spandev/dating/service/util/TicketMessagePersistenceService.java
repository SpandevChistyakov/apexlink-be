package com.spandev.dating.service.util;


import com.spandev.dating.entity.ticket.TicketMessage;
import com.spandev.dating.repository.TicketMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class TicketMessagePersistenceService {

    private final TicketMessageRepository messageRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void saveMessage(TicketMessage message) {

        messageRepository.save(message);
        log.debug("Message saved successfully");
    }
}
