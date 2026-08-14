package com.spandev.dating.dto.messages;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ChatRequestParams {

    @NotNull(message = "ChatId cannot be null")
    private UUID chatId;

    private Instant cursor;
}