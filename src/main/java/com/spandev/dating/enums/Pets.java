package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum Pets {

    NONE(1, "Нет", "Нет"),
    NONE_AND_DOES_NOT_WANT(2, "Нет, и не хочет", "Нет, и не хочу"),
    CAT(3, "Кошка", "Кошка"),
    DOG(4, "Собака", "Собака"),
    VARIOUS(5, "Есть разные", "Есть разные"),
    NA(9999, "Не указано", "Не указано");

    private static final Map<Integer, Pets> BY_ID = new HashMap<>();

    public static final List<PetsDto> CATEGORIES = new ArrayList<>();

    static {
        for (Pets pet : values()) {
            BY_ID.put(pet.id, pet);
            CATEGORIES.add(new PetsDto(pet.id, pet.name, pet.forSettings));
        }
    }

    private final Integer id;

    private final String name;

    private final String forSettings;

    Pets(Integer id, String name, String forSettings) {

        this.id = id;
        this.name = name;
        this.forSettings = forSettings;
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

    @Getter
    public static class PetsDto {

        private final Integer id;

        private final String name;

        private final String forSettings;

        public PetsDto(Integer id, String name, String forSettings) {

            this.id = id;
            this.name = name;
            this.forSettings = forSettings;
        }
    }

}
