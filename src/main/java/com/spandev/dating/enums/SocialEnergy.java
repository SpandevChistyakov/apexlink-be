package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum SocialEnergy {

    // социальная энергия / интроверсия
    // как вы восстанавливаете силы?

    INTROVERT(1, "В одиночестве или в тишине. Большие компании меня утомляют"),
    EXTROVERT(2, "В общении и событиях. Одиночество меня выматывает"),
    NA(9999, "Не указано");

    private static final Map<Integer, SocialEnergy> BY_ID = new HashMap<>();

    static {
        for (SocialEnergy alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    SocialEnergy(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static SocialEnergy fromId(Integer id) {

        if (id == null) return null;
        SocialEnergy result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный SocialEnergy ID: " + id);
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
