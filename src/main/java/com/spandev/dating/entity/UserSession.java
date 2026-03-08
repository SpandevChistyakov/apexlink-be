package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "user_sessions", schema = "v1")
public class UserSession {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_sessions_seq")
    @SequenceGenerator(name = "user_sessions_seq", sequenceName = "v1.user_sessions_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_uuid", nullable = false, referencedColumnName = "uuid_id")
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;

    @Column(name = "refresh_token_hash", nullable = false, unique = true, length = 256)
    private String refreshTokenHash;

    @Column(name = "expires_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant expiresAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "token_last_used_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant tokenLastUsedAt;

    @Column(name = "user_agent", nullable = false, length = 512)
    private String userAgent;

    @Column(name = "ip_address", nullable = false, length = 64)
    private String ipAddress;

    @Column(name = "device_type", nullable = false, length = 20)
    private String deviceType;

    @Column(name = "os", nullable = false, length = 20)
    private String os;

    @Column(name = "browser", length = 20)
    private String browser;

    @Column(name = "browser_version", length = 20)
    private String browserVersion;

    @Column(name = "device_fingerprint", nullable = false, length = 64)
    private String deviceFingerprint;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "city", nullable = false, length = 100)
    private String city;

    @Column(name = "login_method", length = 20)
    private String loginMethod;

    @Column(name = "session_type", length = 20)
    private String sessionType;
}
