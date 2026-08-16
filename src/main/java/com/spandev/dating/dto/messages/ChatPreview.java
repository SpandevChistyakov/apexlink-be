package com.spandev.dating.dto.messages;

import com.spandev.dating.enums.messages.MessageType;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Accessors(chain = true)
public class ChatPreview {

    private UUID chatId;

    private int unreadCnt;

    private String type;

    private Recipient recipient;

    private LastMessage lastMessage;

    @Getter
    @Setter
    @Accessors(chain = true)
    public static class Recipient {

        private String name;

        private UUID uuid;

        private int gender;

        private int age;

        private String avatarUrl;

        private String lastActive;

        private boolean favorite;
    }

    @Getter
    @Setter
    @Accessors(chain = true)
    public static class LastMessage {

        private String content;

        private MessageType type;

        private Instant createdAt;

        private boolean checked;

        private boolean isMine;
    }
}
