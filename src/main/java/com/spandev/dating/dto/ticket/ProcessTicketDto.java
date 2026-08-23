package com.spandev.dating.dto.ticket;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.UUID;

/**
 * DTO для данных, передаваемых в интерфейс сотрудника.
 * При получении очередного обращения!
 * Для обновления данных по обращению используется FullTicketDataForModerator
 */
@Getter
@Setter
@Accessors(chain = true)
public class ProcessTicketDto {

    // передается в данных о жалобе
    private GuiltyUserData userData;

    // передается в данных об обращении в поддержку
    private SupportTicketAuthorData authorData;

    // если жалоба на сообщение
    private ChatToModerate chatToModerate;

    private UUID ticketUuid;

    private List<TicketMessageDto> messageList;
}
