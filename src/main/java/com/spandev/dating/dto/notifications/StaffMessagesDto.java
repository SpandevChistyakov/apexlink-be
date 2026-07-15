package com.spandev.dating.dto.notifications;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * newMessagesCnt - количество новых сообщений в рамках переписки с поддержкой или модерацией
 * newNotificationsCnt - количество новых уведомлений
 */
@Getter
@Setter
@Accessors(chain = true)
public class StaffMessagesDto {

    private int newMessagesCnt;

    private int newNotificationsCnt;
}
