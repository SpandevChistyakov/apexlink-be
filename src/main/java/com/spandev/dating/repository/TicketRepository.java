package com.spandev.dating.repository;

import com.spandev.dating.entity.ticket.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT COUNT(t.id) FROM Ticket t WHERE t.ticketType = 1 AND " +
            "(t.ticketStatus = 1 OR (t.ticketStatus = 2 AND t.updatedAt < :timePoint))")
    int findComplaintsCnt(@Param("timePoint") Instant timePoint);
}
