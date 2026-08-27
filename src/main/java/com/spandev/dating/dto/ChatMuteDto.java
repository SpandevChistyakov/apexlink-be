package com.spandev.dating.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ChatMuteDto {

    @NotNull
    private Long muteUntil;

    @NotNull
    private UUID chatId;
}
