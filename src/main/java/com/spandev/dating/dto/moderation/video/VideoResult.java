package com.spandev.dating.dto.moderation.video;

import com.fasterxml.jackson.annotation.JsonProperty;

public record VideoResult(
        @JsonProperty("video_id") Long videoId,
        @JsonProperty("ai_verdict") String aiVerdict,
        @JsonProperty("ai_score") Double aiScore,
        String reason
) {

}
