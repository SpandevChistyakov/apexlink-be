package com.spandev.dating.dto.moderation;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

public record BatchTextRequest(
        @JsonProperty("user_id") Long userId,
        List<SingleTextRequest> fields
) {

}
