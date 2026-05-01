package com.spandev.dating.dto.moderation;

import com.fasterxml.jackson.annotation.JsonProperty;

public record SingleTextRequest(
        @JsonProperty("user_id") Long userId,
        @JsonProperty("field_name") String fieldName,
        String content
) {

}
