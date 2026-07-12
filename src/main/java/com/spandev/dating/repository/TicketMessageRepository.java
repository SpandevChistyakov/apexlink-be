package com.spandev.dating.repository;

import com.spandev.dating.entity.ticket.TicketMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface TicketMessageRepository extends JpaRepository<TicketMessage, Long> {

    @Query("SELECT t " +
            "FROM TicketMessage t " +
            "JOIN FETCH t.sender " +
            "WHERE t.ticket.id = :ticketId " +
            "ORDER BY t.createdAt ASC")
    List<TicketMessage> findByTicketOrderByCreatedAtAsc(@Param("ticketId") Long ticketId);

    @Query("SELECT t " +
            "FROM TicketMessage t " +
            "JOIN FETCH t.sender " +
            "WHERE t.ticket.uuidId = :uuid " +
            "AND t.ticket.createdBy.uuidId = :userUuid " +
            "ORDER BY t.createdAt ASC")
    List<TicketMessage> findByTicketIdCheckingAuthor(
            @Param("uuid") UUID uuid,
            @Param("userUuid") UUID userUuid);
}
