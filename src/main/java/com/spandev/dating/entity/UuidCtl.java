package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "uuid_ctl", schema = "v1")
public class UuidCtl {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "UNIQUE_CTL_SEQ")
    @SequenceGenerator(name = "UNIQUE_CTL_SEQ", sequenceName = "v1.UNIQUE_CTL_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "uuid", nullable = false, unique = true)
    private UUID uuid;
}
