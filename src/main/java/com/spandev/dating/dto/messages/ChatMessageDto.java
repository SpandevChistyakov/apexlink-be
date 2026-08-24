package com.spandev.dating.dto.messages;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ChatMessageDto {

    private UUID sender;

    private UUID clientMessageId;

    private String content;

    private boolean checked;

    private boolean edited;

    private boolean deleted;

    private Instant createdAt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private ReactionDto reactions;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private AnsweredMessageDto answeredMessage;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private UUID answerToClientMessageId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String answerToContent;
}
