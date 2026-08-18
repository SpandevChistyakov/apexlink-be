package com.spandev.dating.repository;

import com.spandev.dating.entity.MessageReaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface MessageReactionRepository extends JpaRepository<MessageReaction, Long> {

    @Query("SELECT COUNT(r) " +
            "FROM MessageReaction r " +
            "WHERE r.message.clientMessageId = :clientMessageId " +
            "AND r.author.uuidId = :userUuid")
    int countByMessageAndUser(
            @Param("clientMessageId") UUID clientMessageId,
            @Param("userUuid") UUID userUuid
    );

    @Query("SELECT r " +
            "FROM MessageReaction r " +
            "WHERE r.message.clientMessageId = :clientMessageId")
    List<MessageReaction> findAllByUsersAndClientMessageId(
            @Param("clientMessageId") UUID clientMessageId
    );

    @Modifying
    @Query("DELETE " +
            "FROM MessageReaction r " +
            "WHERE r.id = :emojiId " +
            "AND r.message.clientMessageId = :clientMessageId " +
            "AND r.author.uuidId = :uuidId")
    void deleteByIdAndClientMessageIdAndAuthorUuid(
            @Param("emojiId") Long emojiId,
            @Param("clientMessageId") UUID clientMessageId,
            @Param("uuidId") UUID uuidId
    );

    @Query("SELECT EXISTS (SELECT 1 FROM MessageReaction r " +
            "WHERE r.message.id = :messageId " +
            "AND r.author.id = :authorId " +
            "AND r.emoji = :emoji)")
    boolean existsByMessageAndAuthorAndEmoji(
            @Param("messageId") Long messageId,
            @Param("authorId") Long authorId,
            @Param("emoji") String emoji
    );
}
