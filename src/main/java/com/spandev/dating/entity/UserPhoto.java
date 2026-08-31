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
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "user_photos", schema = "v1")
public class UserPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "user_photos_seq")
    @SequenceGenerator(name = "user_photos_seq", sequenceName = "v1.user_photos_seq", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "dir", nullable = false, length = 64)
    private String dir;

    @Column(name = "extension", nullable = false, length = 10)
    private String extension;

    @Column(name = "photo_hash", nullable = false, length = 64)
    private String photoHash;

    @Column(name = "uploaded_at", columnDefinition = "TIMESTAMP WITH TIME ZONE", nullable = false)
    private Instant uploadedAt;

    @Column(name = "is_avatar", nullable = false)
    private Boolean isAvatar;

    @Column(name = "description", length = 50)
    private String description;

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

    @Column(name = "verified", nullable = false)
    private Boolean verified;

    @Column(name = "for_verification", nullable = false)
    private boolean forVerification;

//    @Column(name = "for_test_verification", nullable = false)
//    private boolean forTestVerification;

}
