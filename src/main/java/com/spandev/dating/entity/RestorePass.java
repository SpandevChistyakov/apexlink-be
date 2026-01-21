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
@Table(name = "restore_pass", schema = "v1")
public class RestorePass {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "RESTORE_PASS_SEQ")
    @SequenceGenerator(name = "RESTORE_PASS_SEQ", sequenceName = "v1.RESTORE_PASS_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uuid", nullable = false, referencedColumnName = "uuid_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Column(name = "expires_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant expiresAt;

    @Column(name = "confirmed")
    private Boolean confirmed;

    @Column(name = "canceled")
    private Boolean canceled;

}
