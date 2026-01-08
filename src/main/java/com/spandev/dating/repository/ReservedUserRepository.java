package com.spandev.dating.repository;

import com.spandev.dating.entity.ReservedUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ReservedUserRepository extends JpaRepository<ReservedUser, Long> {

    Optional<ReservedUser> findByEmailHashAndTimeMark(String emailHash, long timeMark);

    Optional<ReservedUser> findByEmailHash(String emailHash);

    void deleteByEmailHashAndTimeMark(String emailHash, long timeMark);
}
