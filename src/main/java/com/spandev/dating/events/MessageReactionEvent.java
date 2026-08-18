package com.spandev.dating.events;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class MessageReactionEvent {

    private UUID clientMessageId;

    private UUID currentUserUuid;

    private UUID chatMateUuid;
}
