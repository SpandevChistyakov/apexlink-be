package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum Smoking {

    ANTI_SMOKING(1, "Против курения", "Против курения"),
    NON_SMOKER_BUT_TOLERANT(2, "Не курит, но не против", "Не курю, но не против"),
    OCCASIONAL_SMOKER(3, "Иногда курит", "Иногда курю"),
    E_CIGARETTE_SMOKER(4, "Курит электронные сигареты", "Курю электронные сигареты"),
    REGULAR_SMOKER(5, "Курит регулярно", "Курю регулярно"),
    NA(9999, "Не указано", "Не указано");

    private static final Map<Integer, Smoking> BY_ID = new HashMap<>();

    public static final List<SmokingDto> CATEGORIES = new ArrayList<>();

    static {
        for (Smoking smoking : values()) {
            BY_ID.put(smoking.id, smoking);
            CATEGORIES.add(new SmokingDto(smoking.id, smoking.name, smoking.forSettings));
        }
    }

    private final Integer id;

    private final String name;

    private final String forSettings;

    Smoking(Integer id, String name, String forSettings) {

        this.id = id;
        this.name = name;
        this.forSettings = forSettings;
    }

    @JsonCreator
    public static Smoking fromId(Integer id) {

        if (id == null) return null;
        Smoking result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Smoking ID: " + id);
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

    @Getter
    public static class SmokingDto {

        private final Integer id;

        private final String name;

        private final String forSettings;

        public SmokingDto(Integer id, String name, String forSettings) {

            this.id = id;
            this.name = name;
            this.forSettings = forSettings;
        }
    }

}
