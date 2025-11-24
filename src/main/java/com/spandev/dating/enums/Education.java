package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Education {

    SECONDARY(1, "Среднее"),
    SECONDARY_SPECIAL(2, "Средне-специальное"),
    STUDENT(3, "Студент"),
    INCOMPLETE_HIGHER(4, "Неоконченное высшее"),
    HIGHER(5, "Высшее"),
    TWO_OR_MORE_HIGHER(6, "Два и более высших"),
    ACADEMIC_DEGREE(7, "Учёная степень"),
    NA(9999, "Не указано");

    private static final Map<Integer, Education> BY_ID = new HashMap<>();

    static {
        for (Education education : values()) {
            BY_ID.put(education.id, education);
        }
    }

    private final Integer id;

    private final String name;

    Education(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Education fromId(Integer id) {

        if (id == null) return null;
        Education result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Education ID: " + id);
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
