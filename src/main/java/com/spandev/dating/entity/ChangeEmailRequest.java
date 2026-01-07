package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "change_email_request", schema = "v1")
public class ChangeEmailRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "change_email_request_seq")
    @SequenceGenerator(name = "change_email_request_seq", sequenceName = "v1.change_email_request_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "new_email", nullable = false, length = 64)
    private String newEmail;

    @Column(name = "old_email", nullable = false, length = 64)
    private String oldEmail;

    @Column(name = "confirm_code", nullable = false)
    private int confirmCode;

    @Column(name = "code_confirmed", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant codeConfirmed;

    @Column(name = "confirmed_from_old_mail", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant confirmedFromOldMail;

    @Column(name = "canceled_from_old_mail", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant canceledFromOldMail;

    @CreationTimestamp
    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "user_agent", nullable = false, length = 128)
    private String userAgent;

    @Column(name = "ip_address", nullable = false, length = 32)
    private String ipAddress;

    @Column(name = "attempts_cnt", nullable = false)
    private int attemptsCnt;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    @Column(name = "success")
    private Boolean success;
}
