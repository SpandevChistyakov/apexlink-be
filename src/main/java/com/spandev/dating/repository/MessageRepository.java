package com.spandev.dating.repository;

import com.spandev.dating.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT COUNT(m) FROM Message m WHERE m.recipient.uuidId = :recipientUuid AND m.checked = FALSE")
    int countUncheckedByUserUuid(@Param("recipientUuid") UUID recipientUuid);

    @Query("SELECT COUNT(m) " +
            "FROM Message m " +
            "WHERE m.recipient.uuidId = :recipientUuid " +
            "AND m.initiator.uuidId = :initUuid " +
            "AND m.checked = FALSE")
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
}
