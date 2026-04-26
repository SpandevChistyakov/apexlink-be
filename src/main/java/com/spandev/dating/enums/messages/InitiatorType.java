package com.spandev.dating.enums.messages;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum InitiatorType {

    USER(1, "пользователь"),
    SYSTEM(2, "система");

    private static final Map<Integer, InitiatorType> BY_ID = new HashMap<>();

    static {
        for (InitiatorType initiatorType : values()) {
            BY_ID.put(initiatorType.id, initiatorType);
        }
    }

    private final Integer id;

    private final String name;

    InitiatorType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static InitiatorType fromId(Integer id) {

        if (id == null) return null;
        InitiatorType result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный InitiatorType ID: " + id);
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
