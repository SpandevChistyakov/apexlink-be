package com.spandev.dating.entity.cacheRecovery;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "redis_template_recovery", schema = "v1")
public class RedisTemplateRecovery {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "redis_template_recovery_seq")
    @SequenceGenerator(name = "redis_template_recovery_seq", sequenceName = "v1.redis_template_recovery_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "ops_for", nullable = false, length = 10)
    private String opsFor;

    @Column(name = "operation", nullable = false, length = 10)
    private String operation;

    @Column(name = "cache_key", nullable = false, length = 128)
    private String cacheKey;

    @Column(name = "cache_value", nullable = false, length = 1024)
    private String cacheValue;
}
