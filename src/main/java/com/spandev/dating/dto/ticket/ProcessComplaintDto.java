package com.spandev.dating.dto.ticket;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;
import java.util.UUID;

/**
 * DTO для данных, передаваемых в интерфейс модератора.
 * При получении очередной жалобы!
 * Для обновления данных по жалобе используется FullTicketDataForModerator
 */
@Getter
@Setter
@Accessors(chain = true)
public class ProcessComplaintDto {

    private GuiltyUserData userData;

    private UUID ticketUuid;

    private List<TicketMessageDto> messageList;
}
