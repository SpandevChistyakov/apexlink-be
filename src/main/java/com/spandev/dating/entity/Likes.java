package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.LocalDateTime;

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
    @JoinColumn(name = "user_likes_id")
    private User userLikes;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_liked_id")
    private User userLiked;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "photo_id")
    private UserPhoto photo;

    @Column(name = "liked_at")
    private LocalDateTime likedAt;
}
