package com.spandev.dating.entity;

import com.spandev.dating.converter.*;
import com.spandev.dating.enums.VideoAnswerType;
import com.spandev.dating.enums.moderation.AiModerationVerdict;
import com.spandev.dating.enums.moderation.AppealStatus;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import com.spandev.dating.enums.moderation.HumanModerationVerdict;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "video_answer", schema = "v1")
public class VideoAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "video_answer_seq")
    @SequenceGenerator(name = "video_answer_seq", sequenceName = "v1.video_answer_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "file_name", nullable = false, unique = true, length = 512)
    private String fileName;

    @Column(name = "answer_type")
    @Convert(converter = VideoAnswerTypeConverter.class)
    private VideoAnswerType answerType;

    @Column(name = "video_hash", nullable = false, unique = true, length = 128)
    private String videoHash;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Column(name = "duration", nullable = false)
    private Long duration;

    @Column(name = "has_watermark")
    private Boolean hasWatermark = false;

    @Column(name = "mime_type", nullable = false, length = 32)
    private String mimeType;

    @Column(name = "created_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant createdAt;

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

    @PrePersist
    void onCreate() {

        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

}
