package com.spandev.dating.dto.ticket;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

/**
 * DTO для данных, передаваемых в интерфейс пользователя и обратно
 */
@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class UserTicketDto {

    private UUID uuidId; // ticketUuid

    private String ticketType; // complaint/support

    private UUID createdBy;

    private String ticketStatus; // открытый/закрытый

    private Instant createdAt;

    private String category;

    private UUID reportedUserUuid;

    private int unreadMessagesCnt;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String reportedContentType; // profile/photo/message
}
