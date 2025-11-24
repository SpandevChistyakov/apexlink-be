package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Smoking {

    ANTI_SMOKING(1, "Против курения"),
    NON_SMOKER_BUT_TOLERANT(2, "Не курит, но не против"),
    OCCASIONAL_SMOKER(3, "Иногда курит"),
    E_CIGARETTE_SMOKER(4, "Курит электронные сигареты"),
    REGULAR_SMOKER(5, "Курит регулярно"),
    NA(9999, "Не указано");

    private static final Map<Integer, Smoking> BY_ID = new HashMap<>();

    static {
        for (Smoking smoking : values()) {
            BY_ID.put(smoking.id, smoking);
        }
    }

    private final Integer id;

    private final String name;

    Smoking(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Smoking fromId(Integer id) {

        if (id == null) return null;
        Smoking result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Smoking ID: " + id);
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
