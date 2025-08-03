package com.spandev.dating.repository;

import com.spandev.dating.entity.UuidCtl;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UuidCtlRepository extends JpaRepository<UuidCtl, Long> {

    Optional<UuidCtl> findByUuid(UUID uuid);
}
