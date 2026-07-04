package com.spandev.dating.entity;

import com.spandev.dating.converter.DeletionReasonConverter;
import com.spandev.dating.converter.RestrictionTypeConverter;
import com.spandev.dating.enums.DeletionReason;
import com.spandev.dating.enums.moderation.RestrictionType;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "user_restriction_history", schema = "v1")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class UserRestrictionHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_restriction_history_seq")
    @SequenceGenerator(name = "user_restriction_history_seq", sequenceName = "v1.user_restriction_history_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "restriction_type", nullable = false)
    @Convert(converter = RestrictionTypeConverter.class)
    private RestrictionType restrictionType;

    @Column(name = "reason", nullable = false)
    @Convert(converter = DeletionReasonConverter.class)
    private DeletionReason reason;

    @Column(name = "restricted_until", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant restrictedUntil;

    @Column(name = "started_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant startedAt;

    @Column(name = "ended_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant endedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "restricted_by", nullable = false)
    private User restrictedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "undone_by")
    private User undoneBy;

    @Column(name = "undone_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant undoneAt;
}