package com.spandev.dating.dto.moderation;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class PendingTextDto {

    private Long moderationId;

    private String contentHash;

    private String userName;

    private int userAge;

    private int gender;

    private String fieldName;

    private String content;

    private long lockedAt;
}
