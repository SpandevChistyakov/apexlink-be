package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Alcohol {

    ANTI_ALCOHOL(1, "Против алкоголя"),
    NON_DRINKER_BUT_TOLERANT(2, "Не пьёт, но не против"),
    OCCASIONAL_DRINKER(3, "Иногда выпивает"),
    NA(9999, "Не указано");

    private static final Map<Integer, Alcohol> BY_ID = new HashMap<>();

    static {
        for (Alcohol alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    Alcohol(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Alcohol fromId(Integer id) {

        if (id == null) return null;
        Alcohol result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Alcohol ID: " + id);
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
