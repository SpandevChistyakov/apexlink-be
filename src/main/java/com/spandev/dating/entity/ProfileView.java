package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "profile_view", schema = "v1")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProfileView {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "profile_view_seq")
    @SequenceGenerator(name = "profile_view_seq", sequenceName = "v1.profile_view_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "viewer", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User viewer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "viewed", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User viewed;

    @Column(name = "viewed_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant viewedAt;

    @Column(name = "checked", nullable = false)
    private boolean checked;
}
