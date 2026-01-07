package com.spandev.dating.repository;

import com.spandev.dating.entity.ChangeEmailRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ChangeEmailRequestRepository extends JpaRepository<ChangeEmailRequest, Long> {

    @Query("SELECT r FROM ChangeEmailRequest r WHERE r.completed = false AND r.newEmail = :mail")
    Optional<ChangeEmailRequest> findFirstNotCompleteByEmail(@Param("mail") String mail);

    @Query("SELECT r FROM ChangeEmailRequest r WHERE r.completed = false AND r.user.id = :userId")
    Optional<ChangeEmailRequest> findFirstNotCompleteByUser(@Param("userId") Long userId);

    @Query("SELECT r FROM ChangeEmailRequest r WHERE r.completed = false")
    List<ChangeEmailRequest> findAllNotCompleted();

}
