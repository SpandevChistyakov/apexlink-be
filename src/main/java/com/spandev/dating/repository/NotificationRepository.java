package com.spandev.dating.repository;

import com.spandev.dating.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("SELECT COUNT(n.id) " +
            "FROM Notification n " +
            "WHERE n.recipient.uuidId = :userUuid " +
            "AND n.readAt IS NULL")
    int findUnreadNotificationsCntByRecipientUuid(@Param("userUuid") UUID userUuid);

    @Query("SELECT n FROM Notification n WHERE n.recipient.uuidId = :uuidId ORDER BY n.readAt DESC")
    List<Notification> findAllByRecipientUuidId(@Param("uuidId") UUID uuidId);

    @Modifying
    @Query("UPDATE Notification n SET n.readAt = CURRENT_TIMESTAMP WHERE n.recipient.uuidId = :userUuid")
    void setAllReadByUser(@Param("userUuid") UUID userUuid);

    @Modifying
    @Query("UPDATE Notification n SET n.readAt = CURRENT_TIMESTAMP WHERE n.id = :id AND n.recipient.id = :userId")
    int markAsRead(@Param("id") Long id,
                   @Param("userId") Long userId);
}
