package com.spandev.dating.dto.messages;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class MessageDto {

    private UUID chatId; // UUID пользователя

    private UUID clientMessageId;

    private String content;

    private String initiatorType;

    private String messageType;

    private Long answerTo;
}
