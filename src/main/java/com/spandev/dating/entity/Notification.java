package com.spandev.dating.entity;

import com.spandev.dating.converter.NotificationTypeConverter;
import com.spandev.dating.enums.NotificationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "notifications", schema = "v1")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "notifications_seq")
    @SequenceGenerator(name = "notifications_seq", sequenceName = "v1.notifications_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient", nullable = false)
    private User recipient;

    @Column(name = "type", nullable = false)
    @Convert(converter = NotificationTypeConverter.class)
    private NotificationType type;

    @Column(name = "message", nullable = false, length = 2000)
    private String message;

    @Column(name = "read_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant readAt;

    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant createdAt;
}
