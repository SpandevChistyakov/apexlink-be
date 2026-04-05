package com.spandev.dating.repository;

import com.spandev.dating.entity.cacheRecovery.CacheableRecovery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CacheableRecoveryRepository extends JpaRepository<CacheableRecovery, Long> {

}


