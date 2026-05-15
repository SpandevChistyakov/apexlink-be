package com.spandev.dating.events;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class UrlUpdateNeededEvent {

    private Long descriptionModerationId;

    private Long photoId;
}
