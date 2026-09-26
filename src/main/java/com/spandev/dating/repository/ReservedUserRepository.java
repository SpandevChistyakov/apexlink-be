package com.spandev.dating.repository;

import com.spandev.dating.entity.ReservedUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface ReservedUserRepository extends JpaRepository<ReservedUser, Long> {

    Optional<ReservedUser> findByEmailHash(String emailHash);

    void deleteByEmailHash(String emailHash);

    @Modifying
    @Query(value = """
            DELETE FROM v1.reserved_users ru
            USING v1.email_registry er
            WHERE ru.email_hash = er.email_hash
              AND er.holder_type = 2 -- 1 = USER, 2 = RESERVED, 3 = CHANGE_REQUEST
              AND er.expires_at IS NOT NULL
              AND er.expires_at < :now
            """, nativeQuery = true)
    int deleteExpiredReservedUsers(@Param("now") Instant now);
}
