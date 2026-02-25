package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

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
    @JoinColumn(name = "user_uuid", nullable = false, referencedColumnName = "uuid_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Column(name = "new_email_encrypted", columnDefinition = "BYTEA")
    private byte[] newEmailEncrypted;

    @Column(name = "new_email_iv", columnDefinition = "BYTEA")
    private byte[] newEmailIv;

    @Column(name = "new_email_hash", length = 64, unique = true)
    private String newEmailHash;

    @Column(name = "old_email_encrypted", columnDefinition = "BYTEA")
    private byte[] oldEmailEncrypted;

    @Column(name = "old_email_iv", columnDefinition = "BYTEA")
    private byte[] oldEmailIv;

    @Column(name = "old_email_hash", length = 64, unique = true)
    private String oldEmailHash;

    @Column(name = "confirm_code", length = 6, nullable = false)
    private String confirmCode;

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

    @Column(name = "ip_address", nullable = false, length = 64)
    private String ipAddress;

    @Column(name = "attempts_cnt", nullable = false)
    private int attemptsCnt;

    @Column(name = "completed", nullable = false)
    private boolean completed;

    @Column(name = "success")
    private Boolean success;
}
