package com.spandev.dating.dto.messages;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class AnsweredMessageDto {

    private UUID clientMessageId;

    private String content;

    private String authorName;

    private boolean deleted;
}
