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
@Table(name = "restore_pass", schema = "v1")
public class RestorePass {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "RESTORE_PASS_SEQ")
    @SequenceGenerator(name = "RESTORE_PASS_SEQ", sequenceName = "v1.RESTORE_PASS_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "email_encrypted", columnDefinition = "BYTEA")
    private byte[] emailEncrypted;

    @Column(name = "email_iv", columnDefinition = "BYTEA")
    private byte[] emailIv;

    @Column(name = "email_hash", length = 64, unique = true)
    private String emailHash;

    @Column(name = "confirm_token", nullable = false, length = 128)
    private String confirmToken;

    @Column(name = "expires_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant expiresAt;

}
