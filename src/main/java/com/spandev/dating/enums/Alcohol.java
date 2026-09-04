package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum Alcohol {

    ANTI_ALCOHOL(1, "Против алкоголя", "Против алкоголя"),
    NON_DRINKER_BUT_TOLERANT(2, "Не пьёт, но не против", "Не пью, но не против"),
    OCCASIONAL_DRINKER(3, "Иногда выпивает", "Иногда выпиваю"),
    NA(9999, "Не указано", "Не указано");

    private static final Map<Integer, Alcohol> BY_ID = new HashMap<>();

    public static final List<AlcoholDto> CATEGORIES = new ArrayList<>();

    static {
        for (Alcohol alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
            CATEGORIES.add(new AlcoholDto(alcohol.id, alcohol.name, alcohol.forSettings));
        }
    }

    private final Integer id;

    private final String name;

    private final String forSettings;

    Alcohol(Integer id, String name, String forSettings) {

        this.id = id;
        this.name = name;
        this.forSettings = forSettings;
    }

    @JsonCreator
    public static Alcohol fromId(Integer id) {

        if (id == null) return null;
        Alcohol result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Alcohol ID: " + id);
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
    public static class AlcoholDto {

        private final Integer id;

        private final String name;

        private final String forSettings;

        public AlcoholDto(Integer id, String name, String forSettings) {

            this.id = id;
            this.name = name;
            this.forSettings = forSettings;
        }
    }

}
