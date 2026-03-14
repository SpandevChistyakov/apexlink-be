package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

@Entity
@Getter
@Setter
@Table(name = "authorities", schema = "v1")
@Accessors(chain = true)
public class Authority {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "authorities_seq")
    @SequenceGenerator(name = "authorities_seq", sequenceName = "v1.authorities_seq", allocationSize = 1)
    @Column(name = "id")
    private Long id;

    @Column(name = "authority", length = 50)
    private String authority;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "role_authority", schema = "v1",
            joinColumns = @JoinColumn(name = "authority_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private List<Role> roleList;
}
