package com.spandev.dating.entity.cacheRecovery;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "cacheable_recovery", schema = "v1")
public class CacheableRecovery {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "cacheable_recovery_seq")
    @SequenceGenerator(name = "cacheable_recovery_seq", sequenceName = "v1.cacheable_recovery_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "cache_name", nullable = false, length = 128)
    private String cacheName;

    @Column(name = "cache_key", nullable = false, length = 1024)
    private String cacheKey;
}
