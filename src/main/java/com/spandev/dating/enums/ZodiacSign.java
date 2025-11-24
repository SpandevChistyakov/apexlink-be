package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum ZodiacSign {

    ARIES(1, "Овен"),
    TAURUS(2, "Телец"),
    GEMINI(3, "Близнецы"),
    CANCER(4, "Рак"),
    LEO(5, "Лев"),
    VIRGO(6, "Дева"),
    LIBRA(7, "Весы"),
    SCORPIO(8, "Скорпион"),
    SAGITTARIUS(9, "Стрелец"),
    CAPRICORN(10, "Козерог"),
    AQUARIUS(11, "Водолей"),
    PISCES(12, "Рыбы");

    private static final Map<Integer, ZodiacSign> BY_ID = new HashMap<>();

    private static final Map<String, ZodiacSign> BY_NAME = new HashMap<>();

    static {
        for (ZodiacSign zodiac : values()) {
            BY_ID.put(zodiac.id, zodiac);
        }
        for (ZodiacSign zodiac : values()) {
            BY_NAME.put(zodiac.name, zodiac);
        }
    }

    private final Integer id;

    private final String name;

    ZodiacSign(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static ZodiacSign fromId(Integer id) {

        if (id == null) return null;
        ZodiacSign result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный ZodiacSign ID: " + id);
        }
        return result;
    }

    public static ZodiacSign fromName(String name) {

        if (name == null) return null;
        ZodiacSign result = BY_NAME.get(name);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный ZodiacSign NAME: " + name);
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
