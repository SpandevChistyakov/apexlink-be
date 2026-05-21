package com.spandev.dating.events;

import com.spandev.dating.enums.moderation.FinalModerationStatus;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class VideoModeratedEvent {

    private UUID userUuid;

    private long videoId;

    private FinalModerationStatus finalStatus;
}
