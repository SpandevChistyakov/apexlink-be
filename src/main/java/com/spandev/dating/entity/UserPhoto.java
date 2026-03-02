package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;
import java.util.List;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "user_photos", schema = "v1")
public class UserPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "USER_PHOTOS_SEQ")
    @SequenceGenerator(name = "USER_PHOTOS_SEQ", sequenceName = "v1.USER_PHOTOS_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Column(name = "dir", nullable = false, length = 64)
    private String dir;

    @Column(name = "extension", nullable = false, length = 10)
    private String extension;

    @Column(name = "photo_hash", nullable = false, length = 64)
    private String photoHash;

    @Column(name = "uploaded_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant uploadedAt;

    @Column(name = "is_avatar", nullable = false)
    private Boolean isAvatar;

    @Column(name = "description", length = 50)
    private String description;

    @OneToMany(mappedBy = "photo", fetch = FetchType.LAZY)
    private List<Likes> likes;

}
