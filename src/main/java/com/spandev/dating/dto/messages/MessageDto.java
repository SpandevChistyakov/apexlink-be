package com.spandev.dating.dto.messages;

import com.spandev.dating.enums.messages.InitiatorType;
import com.spandev.dating.enums.messages.MessageType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class MessageDto {

    @NotNull(message = "ChatId cannot be null")
    private UUID chatId; // UUID пользователя

    @NotNull(message = "ClientMessageId cannot be null")
    private UUID clientMessageId;

    @NotBlank(message = "Content cannot be empty")
    private String content;

    @NotNull(message = "InitiatorType cannot be null")
    private InitiatorType initiatorType;

    @NotNull(message = "MessageType cannot be null")
    private MessageType messageType;

    // clientMessageId сообщения, на которое отвечают
    private UUID answeredMsg;
}
