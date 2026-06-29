package com.spandev.dating.repository;

import com.spandev.dating.entity.ticket.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT COUNT(t.id) FROM Ticket t WHERE t.ticketType = 1 AND " +
            "(t.ticketStatus = 1 OR (t.ticketStatus = 2 AND t.updatedAt < :timePoint))")
    int findComplaintsCnt(@Param("timePoint") Instant timePoint);

    @Query(value = """
            SELECT t.* FROM v1.tickets t
            -- ticket_type = 1 = COMPLAINT (см. enums.ticket.TicketType.java)
            -- ticket_status = 1 = OPEN (см. enums.ticket.TicketStatus.java)
            -- ticket_status = 2 = IN_PROGRESS (см. enums.ticket.TicketStatus.java)
            WHERE t.ticket_type = 1
              AND (t.ticket_status = 1 OR (t.ticket_status = 2 AND t.updated_at < :timePoint))
            ORDER BY t.updated_at ASC
            LIMIT 1
            FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Ticket> findNextToProcess(@Param("timePoint") Instant timePoint);
}
