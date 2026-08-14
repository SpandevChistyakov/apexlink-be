package com.spandev.dating.dto.messages;

import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ChatMateData {

    private UUID chatId;

    private String chatMateAva;

    private String name;

    private int age;

    private int gender;

    private String lastActive;
}
