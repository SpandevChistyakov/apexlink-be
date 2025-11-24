package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Auto {

    NONE(1, "Нет"),
    HAS(2, "Есть"),
    HAS_TWO_OR_MORE(3, "Есть два или более"),
    NA(9999, "Не указано");

    private static final Map<Integer, Auto> BY_ID = new HashMap<>();

    static {
        for (Auto auto : values()) {
            BY_ID.put(auto.id, auto);
        }
    }

    private final Integer id;

    private final String name;

    Auto(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Auto fromId(Integer id) {

        if (id == null) return null;
        Auto result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Auto ID: " + id);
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
