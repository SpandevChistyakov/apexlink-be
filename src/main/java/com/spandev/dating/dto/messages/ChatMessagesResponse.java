package com.spandev.dating.dto.messages;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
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

    @JsonProperty("iBlockedHim")
    private boolean iBlockedHim;

    // заблокирован ли Recipient администрацией платформы
    // заблокировал ли Recipient текущего пользователя
    // чтобы причину нельзя было идентифицировать на клиенте в браузере, это отдаётся в одном поле
    private boolean chatAllowed;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Instant nextCursor;

    private boolean hasMore;
}