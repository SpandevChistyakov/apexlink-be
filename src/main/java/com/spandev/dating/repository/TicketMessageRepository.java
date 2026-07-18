package com.spandev.dating.repository;

import com.spandev.dating.entity.ticket.TicketMessage;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    @Query("SELECT COUNT(m.id) " +
            "FROM TicketMessage m " +
            "WHERE m.ticket.createdBy.uuidId = :userUuid " +
            "AND m.sender.uuidId <> :userUuid " +
            "AND m.checked = FALSE")
    int findUnreadMessagesCntByTicketAuthor(@Param("userUuid") UUID userUuid);

    @Query("SELECT tm.ticket.id AS ticketId, COUNT(tm) AS unreadCount " +
            "FROM TicketMessage tm " +
            "WHERE tm.ticket.id IN :ticketIds " +
            "AND tm.sender.uuidId <> :userUuid " +
            "AND tm.checked = FALSE " +
            "GROUP BY tm.ticket.id")
    List<Object[]> countUnreadMessagesByTicketIds(
            @Param("ticketIds") List<Long> ticketIds,
            @Param("userUuid") UUID userUuid);

    @Modifying
    @Query("UPDATE TicketMessage tm " +
            "SET tm.checked = TRUE " +
            "WHERE tm.ticket.createdBy.uuidId = :userUuid " +
            "AND tm.ticket.uuidId = :ticketUuid")
    void resetTicketMessagesCnt(
            @Param("ticketUuid") UUID ticketUuid,
            @Param("userUuid") UUID ticketCreatorUuid);

    @Query("SELECT tm.id FROM TicketMessage tm WHERE tm.ticket.uuidId = :ticketUuid ORDER BY tm.id DESC")
    List<Long> findLastMessageIdByTicketUuid(@Param("ticketUuid") UUID ticketUuid, Pageable pageable);
}
