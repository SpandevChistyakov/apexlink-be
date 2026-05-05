package com.spandev.dating.entity;

import com.spandev.dating.converter.*;
import com.spandev.dating.enums.UserField;
import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "moderation", schema = "v1", uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "field_name"}))
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Moderation {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "moderation_seq")
    @SequenceGenerator(name = "moderation_seq", sequenceName = "v1.moderation_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "field_name", nullable = false)
    @Convert(converter = UserFieldConverter.class)
    private UserField fieldName;

    @Column(name = "content_hash", nullable = false, length = 64)
    private String contentHash;

    @Column(name = "ai_verdict")
    @Convert(converter = AiModerationVerdictConverter.class)
    private AiModerationVerdict aiVerdict;

    @Column(name = "ai_score", precision = 4, scale = 3)
    private BigDecimal aiScore;

    @Column(name = "ai_checked_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant aiCheckedAt;

    @Column(name = "human_verdict")
    @Convert(converter = HumanModerationVerdictConverter.class)
    private HumanModerationVerdict humanVerdict;

    @Column(name = "human_checked_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant humanCheckedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "human_moderator_id")
    private User humanModerator;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "locked_by")
    private User lockedBy;

    @Column(name = "locked_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant lockedAt;

    @Column(name = "appeal_status")
    @Convert(converter = AppealStatusConverter.class)
    private AppealStatus appealStatus;

    @Column(name = "final_status", nullable = false)
    @Convert(converter = FinalModerationStatusConverter.class)
    private FinalModerationStatus finalStatus;

    @Column(name = "created_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false, columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private Instant updatedAt;

    @PrePersist
    void onCreate() {

        if (createdAt == null) {
            createdAt = Instant.now();
        }

        if (updatedAt == null) {
            updatedAt = Instant.now();
        }
    }

    @PreUpdate
    void onUpdate() {

        updatedAt = Instant.now();
    }
}