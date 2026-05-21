package com.spandev.dating.dto.moderation.video;

import com.fasterxml.jackson.annotation.JsonProperty;

public record VideoRequest(
        @JsonProperty("video_id") Long videoId,
        byte[] content
) {

}
