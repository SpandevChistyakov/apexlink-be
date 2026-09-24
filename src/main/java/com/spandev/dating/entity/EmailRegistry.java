package com.spandev.dating.entity;

import com.spandev.dating.converter.EmailHolderTypeConverter;
import com.spandev.dating.enums.EmailHolderType;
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
@Table(name = "email_registry", schema = "v1")
public class EmailRegistry {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "email_registry_seq")
    @SequenceGenerator(name = "email_registry_seq", sequenceName = "v1.email_registry_seq", allocationSize = 1, schema = "v1")
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @Column(name = "email_hash", length = 64, nullable = false, unique = true)
    private String emailHash;

    /**
     * 1=USER, 2=RESERVED, 3=CHANGE_REQUEST
     */
    @Column(name = "holder_type", nullable = false)
    @Convert(converter = EmailHolderTypeConverter.class)
    private EmailHolderType holderType;

    @Column(name = "holder_id")
    private Long holderId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "expires_at")
    private Instant expiresAt;
}