package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "cities", schema = "v1")
public class City {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "CITIES_SEQ")
    @SequenceGenerator(name = "CITIES_SEQ", sequenceName = "v1.CITIES_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "source_id", nullable = false)
    private Long sourceId;

    @Column(name = "name", nullable = false, length = 128)
    private String name;

    @Column(name = "in_city", nullable = false, length = 128)
    private String inCity;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "area", nullable = false)
    private Area area;
}
