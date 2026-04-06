package com.spandev.dating.repository;

import com.spandev.dating.entity.cacheRecovery.RedisTemplateRecovery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface RedisTemplateRecoveryRepository extends JpaRepository<RedisTemplateRecovery, Long> {

    @Query(value = "SELECT r.in_progress FROM v1.cache_recovery_status r", nativeQuery = true)
    boolean getRecoveryStatus();

    @Modifying
    @Transactional
    @Query(value = "UPDATE v1.cache_recovery_status SET in_progress = TRUE, updated_at = NOW()", nativeQuery = true)
    void setRecoveryStatusTrue();

    @Modifying
    @Transactional
    @Query(value = "UPDATE v1.cache_recovery_status SET in_progress = FALSE, updated_at = NOW()", nativeQuery = true)
    void setRecoveryStatusFalse();

    List<RedisTemplateRecovery> findFirst500ByOrderByIdAsc();
}


