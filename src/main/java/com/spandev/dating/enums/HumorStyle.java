package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum HumorStyle {

    KIND(1, "Добрый, безобидный (ламповый, тёплый)"),
    IRONIC(2, "Ироничный, с самоиронией"),
    DARK(3, "Чёрный юмор (на грани, но не жестокий)"),
    SARCASTIC(4, "Саркастичный, едкий"),
    ABSURD(5, "Абсурдный, неожиданный (Хармс, Монти Пайтон)"),
    NA(9999, "Не указано");

    private static final Map<Integer, HumorStyle> BY_ID = new HashMap<>();

    static {
        for (HumorStyle alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    HumorStyle(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static HumorStyle fromId(Integer id) {

        if (id == null) return null;
        HumorStyle result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный HumorStyle ID: " + id);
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
