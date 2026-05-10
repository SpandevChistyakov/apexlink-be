package com.spandev.dating.dto.moderation.photoDescription;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DescriptionResult(
        @JsonProperty("user_photo_id") Long userPhotoId,
        @JsonProperty("ai_verdict") String aiVerdict,
        @JsonProperty("ai_score") Double aiScore,
        String reason
) {

}
