package com.spandev.dating.events.ticket;

import com.spandev.dating.dto.TicketDto;
import com.spandev.dating.service.kafka.dto.KafkaChatMessage;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.Accessors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Accessors(chain = true)
public class TicketEvent {

    private TicketDto messageData;
}
