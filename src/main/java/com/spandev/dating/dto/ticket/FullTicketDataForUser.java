package com.spandev.dating.dto.ticket;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * DTO для данных, передаваемых в интерфейс пользователя
 */
@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class FullTicketDataForUser {

    private UserTicketDto ticketDto;

    private List<TicketMessageDto> messageList;
}
