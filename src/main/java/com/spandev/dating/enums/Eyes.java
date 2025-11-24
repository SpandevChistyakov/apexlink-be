package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Eyes {

    BLUE(1, "Голубые"),
    GRAY(2, "Серые"),
    GREEN(3, "Зелёные"),
    BROWN(4, "Карие"),
    BLACK(5, "Чёрные"),
    NA(9999, "Не указано");

    private static final Map<Integer, Eyes> BY_ID = new HashMap<>();

    static {
        for (Eyes eyes : values()) {
            BY_ID.put(eyes.id, eyes);
        }
    }

    private final Integer id;

    private final String name;

    Eyes(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Eyes fromId(Integer id) {

        if (id == null) return null;
        Eyes result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Eyes ID: " + id);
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
