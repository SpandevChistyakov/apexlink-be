package com.spandev.dating.dto.ticket;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class TicketMessageDto {

    @NotNull
    private UUID ticketUuid;

    @NotNull
    private UUID senderUuid;

    @NotNull
    private String message;

    // сообщение пользователя или модератора
    private boolean fromUser;

    private String senderName;

    private Instant createdAt;
}
