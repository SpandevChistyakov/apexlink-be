package com.spandev.dating.repository;

import com.spandev.dating.entity.ReservedUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservedUserRepository extends JpaRepository<ReservedUser, Long> {

    Optional<ReservedUser> findByEmailAndTimeMark(String login, long timeMark);

    Optional<ReservedUser> findByEmail(String email);

    void deleteByEmailAndTimeMark(String email, long timeMark);
}
