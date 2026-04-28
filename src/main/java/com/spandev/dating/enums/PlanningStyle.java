package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum PlanningStyle {

    PLANNER(1, "Люблю планировать, у меня всё по расписанию"),
    ROUTINE(2, "Люблю ритуалы и предсказуемость, чтобы день шёл по привычному сценарию"),
    MIXED(3, "Гибкий подход: могу и запланировать, и спонтанно отреагировать"),
    SPONTANEOUS(4, "Спонтанность — моё всё. Планы меня утомляют"),
    NA(9999, "Не указано");

    private static final Map<Integer, PlanningStyle> BY_ID = new HashMap<>();

    static {
        for (PlanningStyle alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    PlanningStyle(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static PlanningStyle fromId(Integer id) {

        if (id == null) return null;
        PlanningStyle result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный PlanningStyle ID: " + id);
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
