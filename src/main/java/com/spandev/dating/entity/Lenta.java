package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "lenta", schema = "v1")
public class Lenta {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "LENTA_SEQ")
    @SequenceGenerator(name = "LENTA_SEQ", sequenceName = "v1.LENTA_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "photo_id", nullable = false)
    private Long photoId;

    @Column(name = "unit", nullable = false)
    private String unit;

    @Column(name = "unit_id", nullable = false)
    private Long unitId;
}
