package com.spandev.dating.events.ticket;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

/**
 * newMessagesCnt - количество новых сообщений в рамках переписки с поддержкой или модерацией
 * newNotificationsCnt - количество новых уведомлений
 * recipientUuid - UUID получателя уведомления
 */
@Getter
@Setter
@Accessors(chain = true)
public class StaffMessageEvent {

    private int newMessagesCnt;

    private int newNotificationsCnt;

    private UUID recipientUuid;
}
