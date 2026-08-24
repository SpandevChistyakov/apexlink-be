package com.spandev.dating.events;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class DeleteMessageEvent {

    // UUID пользователя, которому нужно отправить уведомление об удалении сообщения
    private UUID recipientUuid;

    // UUID пользователя, котороый удалил сообщение
    private UUID chatId;

    private UUID clientMessageId;

    private String type;
}
