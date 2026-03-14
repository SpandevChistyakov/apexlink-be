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
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "restore_pass_seq")
    @SequenceGenerator(name = "restore_pass_seq", sequenceName = "v1.restore_pass_seq", allocationSize = 1)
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
