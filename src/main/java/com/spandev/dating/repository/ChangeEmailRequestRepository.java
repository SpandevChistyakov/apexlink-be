package com.spandev.dating.repository;

import com.spandev.dating.entity.ChangeEmailRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChangeEmailRequestRepository extends JpaRepository<ChangeEmailRequest, Long> {

    @Query("SELECT r FROM ChangeEmailRequest r WHERE r.completed = false AND r.user.uuidId = :userUuid")
    Optional<ChangeEmailRequest> findFirstNotCompleteByUser(@Param("userUuid") UUID userUuid);

    @Query("SELECT r FROM ChangeEmailRequest r WHERE r.completed = FALSE AND r.createdAt < :timePoint")
    List<ChangeEmailRequest> findAllNotCompleted(@Param("timePoint") Instant timePoint);

    @Query("SELECT r " +
            "FROM ChangeEmailRequest r " +
            "WHERE r.codeConfirmed IS NULL " +
            "AND r.completed = FALSE " +
            "AND r.createdAt < :timePoint")
    List<ChangeEmailRequest> findAllNotCompletedAndNotConfirmed(
            @Param("timePoint") Instant timePoint
    );

}
