package com.spandev.dating.dto.moderation.photo;

import com.fasterxml.jackson.annotation.JsonProperty;

public record PhotoRequest(
        @JsonProperty("photo_id") Long photoId,
        byte[] content
) {

}
