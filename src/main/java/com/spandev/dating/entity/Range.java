package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "range", schema = "v1")
public class Range {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "RANGE_SEQ")
    @SequenceGenerator(name = "RANGE_SEQ", sequenceName = "v1.RANGE_SEQ", allocationSize = 1, schema = "v1")
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "gender", nullable = false)
    private String gender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "city", nullable = false)
    private City city;

    @Column(name = "is_active", nullable = false)
    private boolean active;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "languages", columnDefinition = "jsonb")
    private List<String> languages;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "goals", columnDefinition = "jsonb")
    private List<String> goals;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "sports", columnDefinition = "jsonb")
    private List<String> sports;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "na_tele", columnDefinition = "jsonb")
    private List<String> naTele;

    @Column(name = "relations")
    private String relations;

    @Column(name = "children")
    private String children;

    @Column(name = "education")
    private String education;

    @Column(name = "finance")
    private String finance;

    @Column(name = "smoking")
    private String smoking;

    @Column(name = "alcohol")
    private String alcohol;

    @Column(name = "zodiac")
    private String zodiac;

    @Column(name = "eyes")
    private String eyes;

    @Column(name = "hair")
    private String hair;

    @Column(name = "pets")
    private String pets;

    @Column(name = "house")
    private String house;

    @Column(name = "auto")
    private Boolean auto;

    @Column(name = "weight")
    private Integer weight;

    @Column(name = "height")
    private Integer height;

    @Column(name = "verified")
    private Boolean verified;
}
