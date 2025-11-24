package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Children {

    NONE_AND_DOES_NOT_WANT(1, "Нет, и не хочет"),
    NONE_AND_SEEKS_WITHOUT_CHILDREN(2, "Нет, и ищет без детей"),
    POSSIBLE_IN_FUTURE(3, "Возможны в будущем"),
    HAS_AND_WANTS_MORE(4, "Уже есть, хочет ещё"),
    HAS_AND_DOES_NOT_WANT_MORE(5, "Уже есть, больше не хочет"),
    NA(9999, "Не указано");

    private static final Map<Integer, Children> BY_ID = new HashMap<>();

    static {
        for (Children kid : values()) {
            BY_ID.put(kid.id, kid);
        }
    }

    private final Integer id;

    private final String name;

    Children(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Children fromId(Integer id) {

        if (id == null) return null;
        Children result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Children ID: " + id);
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
