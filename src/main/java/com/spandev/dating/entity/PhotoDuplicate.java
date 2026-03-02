package com.spandev.dating.entity;

import jakarta.persistence.*;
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
@Table(name = "photo_duplicates", schema = "v1")
public class PhotoDuplicate {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "photo_duplicates_seq")
    @SequenceGenerator(name = "photo_duplicates_seq", sequenceName = "v1.photo_duplicates_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_user")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User ownerUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loader_user")
    @OnDelete(action = OnDeleteAction.SET_NULL)
    private User loaderUser;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_photo", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UserPhoto userPhoto;

    @Column(name = "photo_hash", nullable = false, length = 64)
    private String photoHash;

    @Column(name = "uploaded_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant uploadedAt;

}
