package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum EmailHolderType {

    USER(1),
    RESERVED(2),
    CHANGE_REQUEST(3);

    private static final Map<Integer, EmailHolderType> BY_ID = new HashMap<>();

    static {
        for (EmailHolderType type : values()) {
            BY_ID.put(type.id, type);
        }
    }

    private final Integer id;

    EmailHolderType(Integer id) {

        this.id = id;
    }

    @JsonCreator
    public static EmailHolderType fromId(Integer id) {

        if (id == null) return null;
        EmailHolderType result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Alcohol ID: " + id);
        }
        return result;
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

}
