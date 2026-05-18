package com.spandev.dating.events;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.UUID;

@Data
@Accessors(chain = true)
public class VerifiedStatusChangedEvent {

    private UUID userUuid;
}
