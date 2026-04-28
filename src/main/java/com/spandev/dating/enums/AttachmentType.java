package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum AttachmentType {

    SECURE(1, "Я уверен(а) в себе и в партнёре. Мне комфортно и рядом, и на расстоянии"),
    ANXIOUS(2, "Иногда я переживаю, что меня могут оставить. Мне важна поддержка и внимание"),
    AVOIDANT(3, "Я ценю личное пространство и свободу. Мне непросто открываться"),
    NA(9999, "Не указано");

    private static final Map<Integer, AttachmentType> BY_ID = new HashMap<>();

    static {
        for (AttachmentType alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    AttachmentType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static AttachmentType fromId(Integer id) {

        if (id == null) return null;
        AttachmentType result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный AttachmentType ID: " + id);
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
