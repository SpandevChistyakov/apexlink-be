package com.spandev.dating.events;

import com.spandev.dating.enums.moderation.Operation;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class UserRestrictionEvent {

    private UUID userUuid;

    private Operation operation;
}
