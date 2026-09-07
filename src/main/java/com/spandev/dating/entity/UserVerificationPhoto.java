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
@Table(name = "user_verification_photos", schema = "v1")
public class UserVerificationPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_verification_photos_seq")
    @SequenceGenerator(name = "user_verification_photos_seq", sequenceName = "v1.user_verification_photos_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "dir", nullable = false, length = 64)
    private String dir;

    @Column(name = "extension", nullable = false, length = 10)
    private String extension;

    @Column(name = "photo_hash", nullable = false, length = 64)
    private String photoHash;

    @Column(name = "uploaded_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant uploadedAt;
}
