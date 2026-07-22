package com.spandev.dating.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;

@Getter
@Setter
@Accessors(chain = true)
public class NotificationDto {

    private Long id;

    private Instant createdAt;

    private boolean checked;

    private String header;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String blockedContent;

    private String reason;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String moderatorComment;
}
