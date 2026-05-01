package com.spandev.dating.dto.moderation;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ModerationResult(
        @JsonProperty("user_id") Long userId,
        @JsonProperty("field_name") String fieldName,
        @JsonProperty("ai_verdict") String aiVerdict,
        @JsonProperty("ai_score") Double aiScore,
        String reason
) {

}
