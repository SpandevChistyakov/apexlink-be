package com.spandev.dating.dto.messages;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.io.Serializable;

@Getter
@Setter
@Accessors(chain = true)
public class EmojiDto implements Serializable {

    private Long id;

    private String emoji;
}
