package com.spandev.dating.dto.ticket;

import com.spandev.dating.enums.ticket.ReportedContentType;
import com.spandev.dating.enums.ticket.TicketType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
@AllArgsConstructor
@NoArgsConstructor
public class TicketDto {

    private UUID createdBy;

    private TicketType ticketType;

    private int category;

    private UUID reportedUser;

    private ReportedContentType reportedContentType;

    // приходит с фронта в случае жалобы на фото
    private Long reportedContentId;

    // приходит с фронта в случае жалобы на сообщение
    private UUID clientMessageId;

    private String message;
}
