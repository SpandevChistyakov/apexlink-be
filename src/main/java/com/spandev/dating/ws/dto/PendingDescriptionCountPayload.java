package com.spandev.dating.ws.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Setter
@Getter
@Accessors(chain = true)
public class PendingDescriptionCountPayload {

    private int count;
}
