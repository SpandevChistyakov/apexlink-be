package com.spandev.dating.repository;

import com.spandev.dating.entity.RestorePass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

public interface RestorePassRepository extends JpaRepository<RestorePass, Long> {

//    Optional<RestorePass> findByEmail(String email);

    List<RestorePass> findAllByExpiresAtAfter(Instant instant);

//    Optional<RestorePass> findByEmailAndConfirmTokenAndExpiresAt(String email, String token, LocalDateTime expiresAt);
//
//    void deleteByEmailAndExpiresAt(String email, LocalDateTime expiresAt);

    @Modifying
    @Query("DELETE FROM RestorePass rp WHERE rp.email = :email")
    void deleteByEmail(@Param("email") String email);
}
