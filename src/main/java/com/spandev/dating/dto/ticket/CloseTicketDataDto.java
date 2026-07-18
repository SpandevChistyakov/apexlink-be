package com.spandev.dating.dto.ticket;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;

import java.util.UUID;

/**
 * При закрытии тикета с фронта приходит id последнего сообщения
 * Проверяем, не появились ли еще сообщения от пользователя.
 * Если появились, то в ответе отправляем обновленный список сообщений, тикет НЕ закрывается.
 * Если сообщений от пользователя больше не было, то закрываем тикет
 */
@Getter
public class CloseTicketDataDto {

    private Long lastMessageId;

    @NotNull
    private UUID ticketUuid;
}
