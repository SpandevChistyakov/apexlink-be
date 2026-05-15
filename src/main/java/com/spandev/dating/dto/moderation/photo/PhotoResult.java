package com.spandev.dating.dto.moderation.photo;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PhotoResult(
        @JsonProperty("photo_id") Long photoId,
        @JsonProperty("ai_verdict") String aiVerdict,
        @JsonProperty("ai_score") Double aiScore,
        String reason
) {

}
