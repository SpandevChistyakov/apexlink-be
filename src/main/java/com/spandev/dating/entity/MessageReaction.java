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
@Table(name = "message_reactions", schema = "v1")
public class MessageReaction {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "message_reactions_seq")
    @SequenceGenerator(name = "message_reactions_seq", sequenceName = "v1.message_reactions_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "message", referencedColumnName = "client_message_id", nullable = false)
    private Message message;

    @Column(name = "emoji", nullable = false, length = 10)
    private String emoji;

    @Column(name = "read_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant readAt;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {

        createdAt = Instant.now();
    }
}