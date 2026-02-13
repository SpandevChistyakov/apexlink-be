package com.spandev.dating.entity;

import com.spandev.dating.enums.VideoAnswerType;
import com.spandev.dating.enumConverter.VideoAnswerTypeConverter;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import java.time.Instant;

@Entity
@Getter
@Setter
@Accessors(chain = true)
@Table(name = "video_answer", schema = "v1")
public class VideoAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "VIDEO_ANSWER_SEQ")
    @SequenceGenerator(name = "VIDEO_ANSWER_SEQ", sequenceName = "v1.VIDEO_ANSWER_SEQ", allocationSize = 1)
    @Column(name = "id", nullable = false, unique = true)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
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

}
