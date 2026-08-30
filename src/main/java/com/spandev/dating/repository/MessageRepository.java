package com.spandev.dating.repository;

import com.spandev.dating.entity.Message;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT COUNT(m) " +
            "FROM Message m " +
            "WHERE m.recipient.uuidId = :recipientUuid " +
            "AND m.checked = FALSE " +
            "AND m.cleared = FALSE")
    int countUncheckedByUserUuid(@Param("recipientUuid") UUID recipientUuid);

    @Query("SELECT COUNT(m) " +
            "FROM Message m " +
            "WHERE m.recipient.uuidId = :recipientUuid " +
            "AND m.initiator.uuidId = :initUuid " +
            "AND m.checked = FALSE " +
            "AND m.cleared = FALSE")
    int findChatMsgCnt(@Param("recipientUuid") UUID recipientUuid, @Param("initUuid") UUID initUuid);

    // Пользовательские чаты
    @Query(value = """
            SELECT DISTINCT ON (LEAST(m.recipient_id, m.initiator_id),
                                GREATEST(m.recipient_id, m.initiator_id))
                m.id, m.content, m.message_type, m.created_at, m.checked,
                m.recipient_id, m.initiator_id
            FROM v1.messages m
            WHERE m.initiator_type = :enumId
              AND (m.recipient_id = :userId OR m.initiator_id = :userId)
            ORDER BY LEAST(m.recipient_id, m.initiator_id),
                     GREATEST(m.recipient_id, m.initiator_id),
                     m.created_at DESC
            """, nativeQuery = true)
    List<Object[]> findUserChatPreviewsRaw(@Param("userId") Long userId, @Param("enumId") int enumId);

    // Системные чаты
    @Query(value = """
            SELECT DISTINCT ON (m.message_type)
                m.id, m.content, m.message_type, m.created_at, m.checked
            FROM v1.messages m
            WHERE m.initiator_type = :enumId
              AND m.recipient_id = :userId
            ORDER BY m.message_type, m.created_at DESC
            """, nativeQuery = true)
    List<Object[]> findSystemChatPreviewsRaw(@Param("userId") Long userId, @Param("enumId") int enumId);

    @Modifying
    @Query("UPDATE Message m " +
            "SET m.checked = TRUE " +
            "WHERE m.initiator.uuidId = :initiator " +
            "AND m.recipient.uuidId = :recipient")
    void setAllReadByInitiatorAndRecipient(
            @Param("initiator") UUID initiator,
            @Param("recipient") UUID recipient
    );

    @Query(value = """
            WITH ranked_messages AS (
                                           SELECT
                                               m.initiator_id,
                                               m.recipient_id,
                                               m.content,
                                               m.created_at,
                                               m.checked,
                                               m.deleted_at,
                                               m.client_message_id,
                                               u.name AS user_name,
                                               u.uuid_id AS user_uuid,
                                               u.birth_date AS birth_date,
                                               u.gender AS gender,
                                               LEAST(m.recipient_id, m.initiator_id) AS chat_left,
                                               GREATEST(m.recipient_id, m.initiator_id) AS chat_right,
                                               ROW_NUMBER() OVER (
                                                   PARTITION BY LEAST(m.recipient_id, m.initiator_id),
                                                                GREATEST(m.recipient_id, m.initiator_id)
                                                   ORDER BY m.created_at DESC
                                               ) AS rn
                                           FROM v1.messages m
                                           JOIN v1.users u ON u.id = (
                                               CASE
                                                   WHEN m.initiator_id = :userId THEN m.recipient_id
                                                   ELSE m.initiator_id
                                               END
                                           )
                                           WHERE (m.recipient_id = :userId OR m.initiator_id = :userId)
                                              AND m.cleared = FALSE
                                       )
                                       SELECT
                                           rm.initiator_id,
                                           rm.content,
                                           rm.created_at,
                                           rm.checked,
                                           rm.deleted_at,
                                           rm.client_message_id,
                                           rm.user_name,
                                           rm.user_uuid,
                                           rm.birth_date,
                                           rm.gender,
                                           (SELECT COUNT(*)
                                            FROM v1.messages m2
                                            WHERE m2.recipient_id = :userId
                                              AND LEAST(m2.recipient_id, m2.initiator_id) = rm.chat_left
                                              AND GREATEST(m2.recipient_id, m2.initiator_id) = rm.chat_right
                                              AND m2.checked = FALSE
                                              AND m2.cleared = FALSE
                                           ) AS unread_cnt
                                       FROM ranked_messages rm
                                       WHERE rm.rn = 1
                                       ORDER BY rm.created_at DESC
            """,
            nativeQuery = true)
    List<Object[]> findChatPreviewsRaw(@Param("userId") Long userId);

    @Query("SELECT m " +
            "FROM Message m " +
            "WHERE m.cleared = FALSE " +
            "AND ((m.initiator.uuidId = :uuid1 AND m.recipient.uuidId = :uuid2) " +
            "OR (m.initiator.uuidId = :uuid2 AND m.recipient.uuidId = :uuid1)) " +
            "ORDER BY m.createdAt DESC")
    List<Message> findFirstPage(
            @Param("uuid1") UUID uuid1,
            @Param("uuid2") UUID uuid2,
            Pageable pageable);

    @Query("SELECT m " +
            "FROM Message m " +
            "WHERE m.cleared = FALSE " +
            "AND ((m.initiator.uuidId = :uuid1 AND m.recipient.uuidId = :uuid2) " +
            "OR (m.initiator.uuidId = :uuid2 AND m.recipient.uuidId = :uuid1)) " +
            "AND m.createdAt < :cursor " +
            "ORDER BY m.createdAt DESC")
    List<Message> findNextPage(
            @Param("uuid1") UUID uuid1,
            @Param("uuid2") UUID uuid2,
            @Param("cursor") Instant cursor,
            Pageable pageable);

    @Query("SELECT m " +
            "FROM Message m " +
            "JOIN FETCH m.initiator " +
            "WHERE m.clientMessageId = :messageId")
    Optional<Message> findWithAuthorByClientMessageId(
            @Param("messageId") UUID messageId
    );

    @Query("SELECT m " +
            "FROM Message m " +
            "JOIN FETCH m.recipient " +
            "JOIN FETCH m.initiator " +
            "WHERE m.clientMessageId = :messageId")
    Optional<Message> findByClientMessageIdWithUsers(
            @Param("messageId") UUID messageId
    );

    Optional<Message> findByClientMessageId(UUID messageId);

    @Query("SELECT m FROM Message m JOIN FETCH m.initiator WHERE m.clientMessageId = :messageId")
    Optional<Message> findByClientMessageIdWithAuthor(@Param("messageId") UUID messageId);

    @Query("SELECT m.id FROM Message m WHERE m.clientMessageId = :clientMsgId")
    Long findIdByClientMessageId(@Param("clientMsgId") UUID clientMsgId);

    @Query("SELECT m FROM Message m " +
            "JOIN FETCH m.initiator " +
            "JOIN FETCH m.recipient " +
            "LEFT JOIN FETCH m.answerTo " +
            "WHERE ((m.initiator.id = :authorId AND m.recipient.id = :guiltyId) " +
            "OR (m.initiator.id = :guiltyId AND m.recipient.id = :authorId)) " +
            "AND m.id < :messageId " +
            "ORDER BY m.id DESC")
    List<Message> findBeforeContext(
            @Param("messageId") Long messageId,
            @Param("authorId") Long authorId,
            @Param("guiltyId") Long guiltyId,
            Pageable pageable
    );

    @Query("SELECT m FROM Message m " +
            "JOIN FETCH m.initiator " +
            "JOIN FETCH m.recipient " +
            "LEFT JOIN FETCH m.answerTo " +
            "WHERE ((m.initiator.id = :authorId AND m.recipient.id = :guiltyId) " +
            "OR (m.initiator.id = :guiltyId AND m.recipient.id = :authorId)) " +
            "AND m.id >= :messageId " +
            "ORDER BY m.id ASC")
    List<Message> findAfterContext(
            @Param("messageId") Long messageId,
            @Param("authorId") Long authorId,
            @Param("guiltyId") Long guiltyId,
            Pageable pageable
    );

    @Modifying
    @Query("UPDATE Message m " +
            "SET m.cleared = TRUE, m.checked = TRUE " +
            "WHERE ((m.initiator.uuidId = :userUuid AND m.recipient.uuidId = :chatMateUuid) " +
            "   OR (m.initiator.uuidId = :chatMateUuid AND m.recipient.uuidId = :userUuid))")
    void clearChat(
            @Param("userUuid") UUID userUuid,
            @Param("chatMateUuid") UUID chatMateUuid
    );
}
