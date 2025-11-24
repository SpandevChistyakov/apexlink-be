package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Pets {

    NONE(1, "Нет"),
    NONE_AND_DOES_NOT_WANT(2, "Нет, и не хочет"),
    CAT(3, "Кошка"),
    DOG(4, "Собака"),
    VARIOUS(5, "Есть разные"),
    NA(9999, "Не указано");

    private static final Map<Integer, Pets> BY_ID = new HashMap<>();

    static {
        for (Pets pet : values()) {
            BY_ID.put(pet.id, pet);
        }
    }

    private final Integer id;

    private final String name;

    Pets(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Pets fromId(Integer id) {

        if (id == null) return null;
        Pets result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Pets ID: " + id);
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
