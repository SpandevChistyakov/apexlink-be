package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "promo", schema = "v1")
public class Promo {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "promo_seq")
    @SequenceGenerator(name = "promo_seq", sequenceName = "v1.promo_seq", allocationSize = 1)
    private Long id;

    @Column(name = "city_id", nullable = false)
    private Long cityId;

    @Column(name = "email_encrypted", nullable = false)
    private byte[] emailEncrypted;

    @Column(name = "email_iv", nullable = false)
    private byte[] emailIv;

    @Column(name = "email_hash", nullable = false, unique = true, length = 64)
    private String emailHash;

    @Column(name = "confirm_token", nullable = false, unique = true)
    private UUID confirmToken;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "invite_token", nullable = false, unique = true)
    private UUID inviteToken;

    @Column(name = "invited_at")
    private Instant invitedAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (confirmToken == null) confirmToken = UUID.randomUUID();
        if (inviteToken == null) inviteToken = UUID.randomUUID();
        if (createdAt == null) createdAt = Instant.now();
    }
}