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
public class BlockUserEvent {

    // UUID пользователя, которому нужно отправить уведомление о том, что чат недоступен
    private UUID recipientUuid;

    // UUID пользователя, которорый блокирует
    private UUID chatId;

    private final String type = "blockUser";
}
