package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "area", schema = "v1")
public class Area {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "AREA_SEQ")
    @SequenceGenerator(name = "AREA_SEQ", sequenceName = "v1.AREA_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "source_id", nullable = false, unique = true)
    private Long sourceId;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "okrug", nullable = false)
    private String okrug;

    @Column(name = "country", nullable = false)
    private String country;

    @OneToMany(mappedBy = "area", fetch = FetchType.LAZY)
    private List<City> cities;
}
