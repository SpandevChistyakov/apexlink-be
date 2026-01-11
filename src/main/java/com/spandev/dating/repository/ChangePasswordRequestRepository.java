package com.spandev.dating.repository;

import com.spandev.dating.entity.ChangePasswordRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChangePasswordRequestRepository extends JpaRepository<ChangePasswordRequest, Long> {

    ChangePasswordRequest findByCompletedFalseAndUserId(Long userId);

    ChangePasswordRequest findByIdAndCompletedFalseAndUserId(Long requestId, Long id);
}
