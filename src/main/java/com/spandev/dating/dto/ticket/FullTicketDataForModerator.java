package com.spandev.dating.dto.ticket;

import com.spandev.dating.dto.user.UserProfileDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * DTO для данных, передаваемых в интерфейс модератора.
 * При обновлении!
 * Для получения очередной жалобы используется ProcessComplaintDto
 */
@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class FullTicketDataForModerator {

    private UserProfileDto profileDto;

    private List<TicketMessageDto> messageList;
}
