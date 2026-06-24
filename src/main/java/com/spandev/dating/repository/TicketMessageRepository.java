package com.spandev.dating.repository;

import com.spandev.dating.entity.ticket.TicketMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketMessageRepository extends JpaRepository<TicketMessage, Long> {

}
