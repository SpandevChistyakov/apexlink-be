package com.spandev.dating.repository;

import com.spandev.dating.entity.RestorePass;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RestorePassRepository extends JpaRepository<RestorePass, Long> {

    Optional<RestorePass> findByEmail(String email);

    Optional<RestorePass> findByEmailAndConfirmTokenAndTimeMark(String email, int token, long timeMark);

    void deleteByEmailAndTimeMark(String email, long timeMark);
}
