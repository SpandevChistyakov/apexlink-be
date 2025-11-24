package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum Goal {

    SERIOUS(1, "Серьёзные отношения"),
    FRIENDSHIP(2, "Дружба"),
    FLIRT(3, "Флирт"),
    ROMANCE(4, "Романтика"),
    MARRIAGE(5, "Создание семьи"),
    OPEN(6, "Свободные отношения"),
    TRIP(7, "Совместное путешествие"),
    RENT(8, "Совместная аренда жилья"),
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
}