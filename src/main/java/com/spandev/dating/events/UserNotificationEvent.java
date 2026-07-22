package com.spandev.dating.events;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserNotificationEvent {

    private UUID recipientUuid;
}
