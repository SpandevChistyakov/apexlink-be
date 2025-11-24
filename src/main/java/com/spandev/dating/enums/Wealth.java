package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Wealth {

    BELOW_AVERAGE(1, "Ниже среднего"),
    AVERAGE(2, "Средний уровень"),
    STABLE_INCOME(3, "Стабильный доход"),
    ABOVE_AVERAGE(4, "Выше среднего"),
    HIGH_INCOME(5, "Высокий доход"),
    NA(9999, "Не указано");

    private static final Map<Integer, Wealth> BY_ID = new HashMap<>();

    static {
        for (Wealth wealth : values()) {
            BY_ID.put(wealth.id, wealth);
        }
    }

    private final Integer id;

    private final String name;

    Wealth(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Wealth fromId(Integer id) {

        if (id == null) return null;
        Wealth result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Wealth ID: " + id);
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
