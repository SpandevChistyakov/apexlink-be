package com.spandev.dating.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;

/**
 * Instant null -> mute навсегда
 */
@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "mute_intervals", schema = "v1")
public class MuteInterval {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "mute_intervals_seq")
    @SequenceGenerator(name = "mute_intervals_seq", sequenceName = "v1.mute_intervals_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_mate_id", nullable = false)
    private User chatMate;

    @Column(name = "mute_until", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant muteUntil;
}
