package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum LifePace {

    // жизненный ритм

    CALM(1, "Размеренный, спокойный. Люблю покой и уют"),
    ACTIVE(2, "Люблю движение, редко сижу на месте"),
    ALWAYS_BUSY(3, "Постоянно в делах, многозадачность — моё всё"),
    NA(9999, "Не указано");

    private static final Map<Integer, LifePace> BY_ID = new HashMap<>();

    static {
        for (LifePace alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    LifePace(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static LifePace fromId(Integer id) {

        if (id == null) return null;
        LifePace result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный LifePace ID: " + id);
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
