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
public class WSMessageDto {

    private UUID chatId; // UUID пользователя

    private String content;

    private int totalMsgCnt;

    private int chatMsgCnt;

    private Boolean delivered;

    private Instant createdAt;

    private UUID clientMessageId;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private AnsweredMessageDto answeredMessage;
}
