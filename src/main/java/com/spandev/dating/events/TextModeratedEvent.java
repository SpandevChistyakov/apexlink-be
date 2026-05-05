package com.spandev.dating.events;

import com.spandev.dating.entity.Moderation;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class TextModeratedEvent {

    private Moderation moderation;
}
