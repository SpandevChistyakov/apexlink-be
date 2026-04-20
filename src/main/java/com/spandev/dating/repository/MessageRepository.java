package com.spandev.dating.repository;

import com.spandev.dating.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("SELECT COUNT(m) FROM Message m WHERE m.recipient.uuidId = :recipientUuid AND m.checked = FALSE")
    Integer countUncheckedByUserUuid(@Param("recipientUuid") UUID recipientUuid);
}
