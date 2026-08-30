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
public class UnblockUserEvent {

    // UUID пользователя, которому нужно отправить уведомление о разблокировке
    private UUID recipientUuid;

    // UUID пользователя, которорый разблокировал
    private UUID chatId;

    private boolean userDeleted;

    private final String type = "unblockUser";
}
