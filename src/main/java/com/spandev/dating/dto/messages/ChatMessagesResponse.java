package com.spandev.dating.dto.messages;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.List;

@Getter
@Setter
@Accessors(chain = true)
public class ChatMessagesResponse {

    private List<ChatMessageDto> messages;

    private int unreadMessagesCnt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Instant nextCursor;

    private boolean hasMore;
}