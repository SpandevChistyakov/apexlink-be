package com.spandev.dating.enums.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum MessageType {

    TEXT(1, "текст"),
    GIFT(2, "подарок"),
    SYSTEM_ALERT(3, "системное предупреждение"),
    SYSTEM_NOTIFICATION(4, "системное уведомление"),
    MODERATION(5, "модерация"),
    SUPPORT(6, "поддержка"),
    ADMINISTRATION(7, "администрация");

    private static final Map<Integer, MessageType> BY_ID = new HashMap<>();

    static {
        for (MessageType messageType : values()) {
            BY_ID.put(messageType.id, messageType);
        }
    }

    private final Integer id;

    private final String name;

    MessageType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static MessageType fromId(Integer id) {

        if (id == null) return null;
        MessageType result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный MessageType ID: " + id);
        }
        return result;
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

    @Override
    public String toString() {

        return name;
    }
}
