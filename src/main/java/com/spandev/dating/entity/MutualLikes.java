package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "mutual_likes", schema = "v1")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class MutualLikes {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "mutual_likes_seq")
    @SequenceGenerator(name = "mutual_likes_seq", sequenceName = "v1.mutual_likes_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "first_user", nullable = false)
    private User firstUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "second_user", nullable = false)
    private User secondUser;

    @Column(name = "matched_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant matchedAt;

    @Column(name = "first_checked", nullable = false)
    private boolean firstChecked;

    @Column(name = "second_checked", nullable = false)
    private boolean secondChecked;

}
