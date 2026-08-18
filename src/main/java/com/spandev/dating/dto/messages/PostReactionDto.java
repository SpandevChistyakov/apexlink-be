package com.spandev.dating.dto.messages;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

/**
 * Приходит с фронта, когда пользователь ставит реакцию на сообщение
 */
@Getter
@Setter
@Accessors(chain = true)
public class PostReactionDto {

    @NotNull(message = "ChatId cannot be null")
    private UUID chatId;

    @NotNull(message = "ClientMessageId cannot be null")
    private UUID clientMessageId;

    @NotBlank(message = "Emoji cannot be empty")
    private String emoji;
}
