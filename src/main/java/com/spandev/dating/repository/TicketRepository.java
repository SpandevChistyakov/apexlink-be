package com.spandev.dating.repository;

import com.spandev.dating.entity.ticket.Ticket;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.ticket.ReportedContentType;
import com.spandev.dating.enums.ticket.TicketStatus;
import com.spandev.dating.enums.ticket.TicketType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    @Query("SELECT COUNT(t.id) " +
            "FROM ComplaintTicket t " +
            "WHERE (t.ticketStatus = 1 OR (t.ticketStatus = 2 AND t.assignedTo IS NULL)) " +
            "AND (t.reportedUser.deletionReason IS NULL OR t.reportedUser.deletionReason = :reason)")
    int findComplaintsCnt(@Param("reason") DeletionReason reason);

    @Query("SELECT COUNT(t.id) " +
            "FROM SupportTicket t " +
            "WHERE (t.ticketStatus = 1 OR (t.ticketStatus = 2 AND t.assignedTo IS NULL)) ")
    int findSupportCnt();

    @Query("SELECT COUNT(t.id) " +
            "FROM Ticket t " +
            "WHERE t.ticketStatus = 2 " +
            "AND t.ticketType = :ticketType " +
            "AND t.assignedTo.uuidId = :userUuid")
    int findPersonalQueueCnt(
            @Param("userUuid") UUID userUuid,
            @Param("ticketType") TicketType ticketType);

    @Query("SELECT t " +
            "FROM Ticket t " +
            "JOIN FETCH t.assignedTo assigned " +
            "WHERE (t.ticketStatus = 2 OR t.ticketStatus = 3) " +
            "AND t.updatedAt < :timePoint ")
    List<Ticket> findAllExpiredInPersonalQueue(
            @Param("timePoint") Instant timePoint);

    @Query(value = """
            -- ticket_type = 1 = COMPLAINT (см. enums.ticket.TicketType.java)
            -- ticket_status = 1 = OPEN (см. enums.ticket.TicketStatus.java)
            -- ticket_status = 2 = IN_PROGRESS (см. enums.ticket.TicketStatus.java)
            SELECT t.* FROM v1.tickets t
                                  JOIN v1.users u ON u.id = t.reported_user
                                  JOIN v1.users u2 ON u2.id = t.created_by
                                  WHERE t.ticket_type = 1
                                    AND (u.deletion_reason IS NULL OR u.deletion_reason = :reason)
                                    --AND (t.ticket_status = 1 OR (t.ticket_status = 2 AND t.updated_at < :timePoint))
                                    AND (t.ticket_status = 1 OR (t.ticket_status = 2 AND t.locked_by IS NULL))
                                  ORDER BY t.updated_at ASC
                                  LIMIT 1
                                  FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Ticket> findNextComplaintToProcess(
            @Param("reason") int reason
    );

    @Query(value = """
            SELECT t.* FROM v1.tickets t
                                  WHERE t.ticket_type = 2 -- SUPPORT
                                  AND (t.ticket_status = 1 OR (t.ticket_status = 2 AND t.locked_by IS NULL))
                                  ORDER BY t.updated_at ASC
                                  LIMIT 1
                                  FOR UPDATE SKIP LOCKED
            """, nativeQuery = true)
    Optional<Ticket> findNextSupportTicketToProcess();

    @Query(value = """
            SELECT t.*
                        FROM v1.tickets t
                        LEFT JOIN v1.users u ON t.reported_user = u.id
                        JOIN v1.users u2 ON u2.id = t.created_by
                        WHERE t.ticket_status = 2
                        AND t.ticket_type = :type
                        AND t.assigned_to = :userId
                        ORDER BY t.updated_at LIMIT 1
            """, nativeQuery = true)
    Optional<Ticket> findNextToProcessInPersonalQueue(
            @Param("userId") Long userId,
            @Param("type") int type
    );

    @Query("SELECT EXISTS(" +
            "SELECT 1 FROM ComplaintTicket t " +
            "WHERE t.reportedUser.uuidId = :userUuid " +
            "AND t.reportedContentType = :type " +
            "AND t.closedAt IS NULL " +
            ")")
    boolean hasActiveProfileComplaint(
            @Param("userUuid") UUID userUuid,
            @Param("type") ReportedContentType type);

    @Query("SELECT EXISTS(" +
            "SELECT 1 FROM Ticket t " +
            "WHERE t.reportedContentType = :type " +
            "AND t.reportedContentId = :id " +
            "AND t.closedAt IS NULL " +
            ")")
    boolean hasActiveComplaint(
            @Param("type") ReportedContentType type,
            @Param("id") Long id);

    @Query("SELECT t " +
            "FROM Ticket t " +
            "JOIN FETCH t.createdBy " +
            "LEFT JOIN FETCH t.assignedTo " +
            "WHERE t.uuidId = :uuidId")
    Optional<Ticket> findByUuidId(@Param("uuidId") UUID uuidId);

    @Query("SELECT t " +
            "FROM Ticket t " +
            "WHERE t.lockedBy.uuidId = :userUuid " +
            "AND t.ticketStatus = :status")
    List<Ticket> countPersonalQueueTickets(
            @Param("userUuid") UUID userUuid,
            @Param("status") TicketStatus status);

    @Modifying
    @Query("UPDATE Ticket t " +
            "SET t.assignedTo = NULL, t.lockedAt = NULL, t.lockedBy = NULL, t.ticketStatus = 2 " +
            "WHERE t.id IN :ticketIds")
    void resetAssignment(@Param("ticketIds") List<Long> ticketIds);

    @Query("SELECT t FROM Ticket t " +
            "LEFT JOIN TicketMessage tm ON tm.ticket.id = t.id " +
            "AND tm.checked = FALSE " +
            "AND tm.sender.uuidId != :createdBy " +
            "WHERE t.createdBy.uuidId = :createdBy " +
            "AND (" +
            "    :ticketStatus = 'ALL' OR " +
            "    (:ticketStatus = 'OPEN' AND t.ticketStatus != 5) OR " +
            "    (:ticketStatus = 'CLOSED' AND t.ticketStatus = 5)" +
            ") " +
            "GROUP BY t.id " +
            "ORDER BY COUNT(tm.id) DESC, t.createdAt DESC")
    Page<Ticket> findAllSortedByUnread(
            @Param("createdBy") UUID createdBy,
            @Param("ticketStatus") String ticketStatus,
            Pageable pageable
    );

    @Query("SELECT t " +
            "FROM Ticket t " +
            "JOIN FETCH t.createdBy u " +
            "WHERE t.updatedAt < :timePoint " +
            "AND t.ticketStatus = :status")
    List<Ticket> findAllExpired(
            @Param("timePoint") Instant timePoint,
            @Param("status") TicketStatus status
    );
}
