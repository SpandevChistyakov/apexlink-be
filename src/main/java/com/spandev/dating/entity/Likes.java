package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "likes", schema = "v1")
public class Likes {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "LIKES_SEQ")
    @SequenceGenerator(name = "LIKES_SEQ", sequenceName = "v1.LIKES_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_init")
    private User userInit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_target")
    private User userTarget;

    @Column(name = "likes")
    private Boolean likes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "photo_id")
    private UserPhoto photo;

    @Column(name = "liked_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant likedAt;
}
