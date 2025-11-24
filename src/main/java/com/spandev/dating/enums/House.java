package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum House {

    OWN_HOUSE(1, "Свой дом"),
    OWN_APARTMENT(2, "Своя квартира"),
    OWN_ROOM(3, "Своя комната"),
    RENTS_HOUSE(4, "Снимает дом"),
    RENTS_APARTMENT(5, "Снимает квартиру"),
    RENTS_ROOM(6, "Снимает комнату"),
    LIVES_WITH_PARENTS(7, "Живёт у родителей"),
    NO_HOUSING(8, "Без жилья"),
    NA(9999, "Не указано");

    private static final Map<Integer, House> BY_ID = new HashMap<>();

    static {
        for (House house : values()) {
            BY_ID.put(house.id, house);
        }
    }

    private final Integer id;

    private final String name;

    House(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static House fromId(Integer id) {

        if (id == null) return null;
        House result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный House ID: " + id);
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
