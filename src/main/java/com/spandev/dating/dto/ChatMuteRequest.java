package com.spandev.dating.dto;

import com.spandev.dating.enums.messages.MuteInterval;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ChatMuteRequest {

    private MuteInterval interval;

    @NotNull
    private UUID chatId;
}
