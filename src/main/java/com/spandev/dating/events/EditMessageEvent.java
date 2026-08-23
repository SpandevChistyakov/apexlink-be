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
public class EditMessageEvent {

    // UUID пользователя, которому нужно отправить уведомление о редактировании сообщения
    private UUID recipientUuid;

    // UUID пользователя, котороый отредактировал сообщение
    private UUID chatId;

    private UUID clientMessageId;

    private String content;

    private String type;
}
