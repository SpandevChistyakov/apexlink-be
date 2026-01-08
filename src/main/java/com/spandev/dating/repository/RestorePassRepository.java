package com.spandev.dating.repository;

import com.spandev.dating.entity.RestorePass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface RestorePassRepository extends JpaRepository<RestorePass, Long> {

    List<RestorePass> findAllByExpiresAtAfter(Instant instant);

    @Modifying
    @Query("DELETE FROM RestorePass rp WHERE rp.emailHash = :emailHash")
    void deleteByEmail(@Param("emailHash") String emailHash);
}
