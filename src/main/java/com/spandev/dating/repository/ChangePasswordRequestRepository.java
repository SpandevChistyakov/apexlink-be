package com.spandev.dating.repository;

import com.spandev.dating.entity.ChangePasswordRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ChangePasswordRequestRepository extends JpaRepository<ChangePasswordRequest, Long> {

    ChangePasswordRequest findByCompletedFalseAndUserUuidId(UUID userUuid);

    ChangePasswordRequest findByIdAndCompletedFalseAndUserUuidId(Long requestId, UUID userUuid);
}
