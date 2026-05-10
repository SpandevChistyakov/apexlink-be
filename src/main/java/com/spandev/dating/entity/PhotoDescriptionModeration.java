package com.spandev.dating.entity;

import com.spandev.dating.converter.AiModerationVerdictConverter;
import com.spandev.dating.converter.AppealStatusConverter;
import com.spandev.dating.converter.FinalModerationStatusConverter;
import com.spandev.dating.converter.HumanModerationVerdictConverter;
import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "photo_description_moderation", schema = "v1")
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class PhotoDescriptionModeration {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "photo_description_moderation_seq")
    @SequenceGenerator(name = "photo_description_moderation_seq", sequenceName = "v1.photo_description_moderation_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_photo_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private UserPhoto userPhoto;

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