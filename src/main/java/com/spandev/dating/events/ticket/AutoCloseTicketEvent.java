package com.spandev.dating.events.ticket;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class AutoCloseTicketEvent {

    private int newMessagesCnt;

    private UUID recipientUuid;
}
