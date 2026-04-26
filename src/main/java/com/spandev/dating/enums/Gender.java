package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Gender {
    MALE(1, "МУЖ"),
    FEMALE(2, "ЖЕН");

    private static final Map<Integer, Gender> BY_ID = new HashMap<>();

    static {
        for (Gender accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;

    private final String name;

    Gender(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Gender fromId(Integer id) {

        if (id == null) return null;
        Gender result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Gender ID: " + id);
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
