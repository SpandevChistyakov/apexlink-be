package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum ConflictStyle {

    DISCUSS(1, "Обсуждаю сразу, пока не решим"),
    TIME_NEEDED(2, "Мне нужно время подумать, потом возвращаюсь к разговору"),
    COMPROMISE(3, "Ищу компромисс, чтобы оба остались довольны"),
    AVOID(4, "Мне сложно, могу уйти или замолчать, чтобы избежать скандала"),
    NA(9999, "Не указано");

    private static final Map<Integer, ConflictStyle> BY_ID = new HashMap<>();

    static {
        for (ConflictStyle alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    ConflictStyle(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static ConflictStyle fromId(Integer id) {

        if (id == null) return null;
        ConflictStyle result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный ConflictStyle ID: " + id);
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
