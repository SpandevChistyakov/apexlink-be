package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum TravelStyle {

    BEACH(1, "Пляжный отдых (море, солнце, безделье)"),
    CITIES(2, "Города и экскурсии (музеи, архитектура, незнакомые улочки)"),
    HIKING(3, "Походы и природа (лес, горы, палатки)"),
    ROAD(4, "Автопутешествия (дорога, свобода маршрута, стихийные остановки)"),
    WEEKEND(5, "Короткие поездки на выходные (город + природа в одном)"),
    NA(9999, "Не указано");

    private static final Map<Integer, TravelStyle> BY_ID = new HashMap<>();

    static {
        for (TravelStyle alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    TravelStyle(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static TravelStyle fromId(Integer id) {

        if (id == null) return null;
        TravelStyle result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный TravelStyle ID: " + id);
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
