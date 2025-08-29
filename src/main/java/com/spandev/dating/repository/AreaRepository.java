package com.spandev.dating.repository;

import com.spandev.dating.entity.Area;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AreaRepository extends JpaRepository<Area, Long> {

    Area findBySourceId(Long sourceId);
}
