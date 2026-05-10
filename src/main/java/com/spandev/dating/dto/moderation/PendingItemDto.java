package com.spandev.dating.dto.moderation;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class PendingItemDto {

    private Long moderationId;

    private String contentHash;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String userName;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer userAge;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Integer gender;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String fieldName;

    private String content;

    private long lockedAt;
}
