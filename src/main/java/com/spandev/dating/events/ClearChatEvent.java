package com.spandev.dating.events;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.UUID;

@Data
@Accessors(chain = true)
public class ClearChatEvent {

    // Инициатор. Тот, кто очистил чат
    private UUID userUuid;

    // Собеседник. Ему отправляем уведомление об очистке чата
    private UUID recipientUuid;

    private int unreadCnt;

    private final String type = "clearChat";
}
