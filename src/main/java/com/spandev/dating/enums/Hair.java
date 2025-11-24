package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Hair {

    BLONDE(1, "Блонд"),
    LIGHT_BROWN(2, "Русые"),
    BROWN(3, "Шатен"),
    BRUNETTE(4, "Брюнет"),
    RED(5, "Рыжие"),
    DYED(6, "Цветные (крашеные)"),
    NA(9999, "Не указано");

    private static final Map<Integer, Hair> BY_ID = new HashMap<>();

    static {
        for (Hair hair : values()) {
            BY_ID.put(hair.id, hair);
        }
    }

    private final Integer id;

    private final String name;

    Hair(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Hair fromId(Integer id) {

        if (id == null) return null;
        Hair result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Hair ID: " + id);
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
