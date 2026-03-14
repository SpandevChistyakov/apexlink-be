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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "area_seq")
    @SequenceGenerator(name = "area_seq", sequenceName = "v1.area_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "source_id", nullable = false, unique = true)
    private Long sourceId;

    @Column(name = "name", nullable = false, length = 64)
    private String name;

    @Column(name = "okrug", nullable = false, length = 128)
    private String okrug;

    @Column(name = "country", nullable = false, length = 16)
    private String country;

    @OneToMany(mappedBy = "area", fetch = FetchType.LAZY)
    private List<City> cities;
}
