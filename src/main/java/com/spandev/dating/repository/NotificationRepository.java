package com.spandev.dating.repository;

import com.spandev.dating.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT COUNT(n.id) " +
            "FROM Notification n " +
            "WHERE n.recipient.uuidId = :userUuid " +
            "AND n.readAt IS NULL")
    int findUnreadNotificationsCntByRecipientUuid(@Param("userUuid") UUID userUuid);
}
