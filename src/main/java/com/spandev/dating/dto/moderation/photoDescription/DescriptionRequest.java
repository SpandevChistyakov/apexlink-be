package com.spandev.dating.dto.moderation.photoDescription;

import com.fasterxml.jackson.annotation.JsonProperty;

public record DescriptionRequest(
        @JsonProperty("user_photo_id") Long userPhotoId,
        String content
) {

}
