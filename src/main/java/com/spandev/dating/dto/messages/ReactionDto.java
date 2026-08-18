package com.spandev.dating.dto.messages;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ReactionDto implements Serializable {

    private UUID chatId;

    private UUID clientMessageId;

    private UUID userUuid;

    @JsonInclude(JsonInclude.Include.NON_EMPTY)
    private List<EmojiDto> emojis;

    private String type;
}
