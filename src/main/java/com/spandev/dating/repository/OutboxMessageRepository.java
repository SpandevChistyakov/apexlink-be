package com.spandev.dating.repository;

import com.spandev.dating.entity.OutboxMessage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxMessageRepository extends JpaRepository<OutboxMessage, Long> {

    void deleteByAggregateId(Long aggregateId);
}
