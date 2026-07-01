package com.spandev.dating.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.spandev.dating.enums.moderation.FinalModerationStatus;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class VideoAnswerDto implements Serializable {

    private long id;

    private String userUuid;

    private String fileName;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String videoHash;

    private Long expiresAt;

    private Integer answerType;

    private long fileSize;

    private long duration;

    private FinalModerationStatus finalStatus;

    private String url;
}
