package com.spandev.dating.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

@Getter
@Setter
@Accessors(chain = true)
public class GlobalSoundSettingsDto {

    private boolean notifyChatMessages;

    private boolean notifyGuests;

    private boolean notifyGifts;

    private boolean notifySupport;

    private boolean notifySystem;
}
