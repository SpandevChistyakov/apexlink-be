package com.spandev.dating.repository;

import com.spandev.dating.entity.ChangePasswordRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.UUID;

public interface ChangePasswordRequestRepository extends JpaRepository<ChangePasswordRequest, Long> {

    ChangePasswordRequest findByCompletedFalseAndUserUuidId(UUID userUuid);

    ChangePasswordRequest findByIdAndCompletedFalseAndUserUuidId(Long requestId, UUID userUuid);

    @Modifying
    @Query("DELETE FROM ChangePasswordRequest r WHERE r.createdAt < :minutesAgo")
    int clearExpiredRequests(@Param("minutesAgo") Instant minutesAgo);
}
