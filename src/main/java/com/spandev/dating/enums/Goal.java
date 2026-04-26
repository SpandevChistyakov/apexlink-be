package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Getter
public enum Goal {

    SERIOUS(1, "Серьёзные отношения"),
    MARRIAGE(2, "Создание семьи"),
    NA(9999, "Не указано");

    private static final Map<Integer, Goal> BY_ID = new HashMap<>();

    static {
        for (Goal goal : values()) {
            BY_ID.put(goal.id, goal);
        }
    }

    private final Integer id;

    private final String name;

    Goal(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Goal fromId(Integer id) {

        if (id == null) {
            return null;
        }
        return BY_ID.get(id);
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

    @Override
    public String toString() {

        return name;
    }

    public static boolean hasId(Integer id) {

        for (Goal goal : values()) {

            if (Objects.equals(goal.getId(), id)) return true;
        }
        return false;
    }
}