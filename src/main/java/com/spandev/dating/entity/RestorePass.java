package com.spandev.dating.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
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

    @Email
    @Column(name = "email", nullable = false, unique = true, length = 64)
    private String email;

    @Column(name = "confirm_token", nullable = false, length = 128)
    private String confirmToken;

    @Column(name = "expires_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant expiresAt;

}
