package com.spandev.dating.repository;

import com.spandev.dating.entity.User;
import com.spandev.dating.entity.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    @Query("SELECT s FROM UserSession s JOIN FETCH s.user u WHERE s.refreshTokenHash = :tokenHash")
    Optional<UserSession> findByRefreshTokenHash(@Param("tokenHash") String tokenHash);

    @Modifying
    @Query("DELETE FROM UserSession us WHERE us.user.uuidId = :userUuid")
    void deleteAllByUser(@Param("userUuid") UUID userUuid);

    @Modifying
    @Query("DELETE FROM UserSession u WHERE u.refreshTokenHash = :tokenHashed")
    void deleteByRefreshToken(@Param("tokenHashed") String tokenHashed);

    @Query("SELECT s FROM UserSession s JOIN FETCH s.user u WHERE s.id = :id")
    UserSession findBySessionId(@Param("id") Long id);

    void deleteAllByUserAndIdNotIn(User current, List<Long> ids);

    List<UserSession> findByUserAndExpiresAtAfter(User currentUser, Instant now);

    @Modifying
    @Query("DELETE FROM UserSession u WHERE u.expiresAt < :now")
    int deleteExpiredSessions(@Param("now") Instant now);

}

