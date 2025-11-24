package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Sports {

    RUNNING(1, "Бег"),
    WALKING(2, "Ходьба"),
    FITNESS(3, "Фитнес"),
    SWIMMING(4, "Плаванье"),
    CYCLING(5, "Велосипед"),
    ROLLER_SKATING(6, "Ролики"),
    SKIING(7, "Лыжи"),
    GYM(8, "Качалка"),
    EXTREME_SPORTS(9, "Экстрим"),
    MARTIAL_ARTS(10, "Единоборства"),
    YOGA(11, "Йога"),
    TEAM_GAMES(12, "Командные игры"),
    DANCING(13, "Танцы"),
    FOOTBALL(14, "Футбол"),
    VOLLEYBALL(15, "Волейбол"),
    HOCKEY(16, "Хоккей"),
    SKATING(17, "Коньки"),
    PILATES(18, "Пилатес"),
    GYMNASTICS(19, "Гимнастика"),
    ROCK_CLIMBING(20, "Скалолазанье"),
    WORKOUT(21, "Воркаут"),
    NA(9999, "Не указано");

    private static final Map<Integer, Sports> BY_ID = new HashMap<>();

    static {
        for (Sports sport : values()) {
            BY_ID.put(sport.id, sport);
        }
    }

    private final Integer id;

    private final String name;

    Sports(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Sports fromId(Integer id) {

        if (id == null) return null;
        Sports result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Sports ID: " + id);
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
