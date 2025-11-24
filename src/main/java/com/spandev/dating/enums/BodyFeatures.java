package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public enum BodyFeatures {

    TATTOO(1, "Тату"),
    PIERCING(2, "Пирсинг"),
    FRECKLES(3, "Веснушки"),
    SCARS(4, "Шрамы"),
    NA(9999, "Не указано");

    private static final Map<Integer, BodyFeatures> BY_ID = new HashMap<>();

    static {
        for (BodyFeatures feature : values()) {
            BY_ID.put(feature.id, feature);
        }
    }

    private final Integer id;

    private final String name;

    BodyFeatures(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static BodyFeatures fromId(Integer id) {

        if (id == null) return null;
        BodyFeatures result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный BodyFeatures ID: " + id);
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
