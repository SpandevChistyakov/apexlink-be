package com.spandev.dating.repository;

import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.enums.DeletionReason;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT COUNT(t.id) " +
            "FROM ComplaintTicket t " +
            "WHERE (t.ticketStatus = 1 OR (t.ticketStatus = 2 AND t.updatedAt < :timePoint)) " +
            "AND (t.reportedUser.deletionReason IS NULL OR t.reportedUser.deletionReason = :reason)")
    int findComplaintsCnt(@Param("timePoint") Instant timePoint, @Param("reason") DeletionReason reason);

    @Query(value = """
            -- ticket_type = 1 = COMPLAINT (см. enums.ticket.TicketType.java)
            -- ticket_status = 1 = OPEN (см. enums.ticket.TicketStatus.java)
            -- ticket_status = 2 = IN_PROGRESS (см. enums.ticket.TicketStatus.java)
            SELECT t.* FROM v1.tickets t
                                  JOIN v1.users u ON u.id = t.reported_user
                                  WHERE t.ticket_type = 1
                                    AND (u.deletion_reason IS NULL OR u.deletion_reason = :reason)
                                    AND (t.ticket_status = 1 OR (t.ticket_status = 2 AND t.updated_at < :timePoint))
                                  ORDER BY t.updated_at ASC
                                  LIMIT 1
                                  FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Ticket> findNextToProcess(
            @Param("timePoint") Instant timePoint,
            @Param("reason") int reason
    );

    @Query("SELECT EXISTS(" +
            "SELECT 1 FROM Ticket t " +
            "WHERE t.reportedUser.uuidId = :userUuid " +
            "AND t.closedAt IS NULL " +
            ")")
    boolean hasActiveComplaint(@Param("userUuid") UUID userUuid);

    @Query("SELECT t FROM Ticket t JOIN FETCH t.reportedUser WHERE t.createdBy.uuidId = :createdByUuid")
    List<Ticket> findAllByCreatedByUuidId(@Param("createdByUuid") UUID createdByUuid);

    @Query("SELECT t FROM Ticket t JOIN FETCH t.createdBy WHERE t.uuidId = :uuidId")
    Optional<Ticket> findByUuidId(@Param("uuidId") UUID uuidId);
}
