package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum NaTele {

    PIRSING("PIRSING"), // Пирсинг
    TATU("TATU"), // Тату
    SHRAMI("SHRAMI"), // Шрамы
    VESNUSHKI("VESNUSHKI"); // Веснушки

    private final String code;

    NaTele(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static NaTele fromCode(String code) {

        if (code == null) return null;
        for (NaTele l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный NaTele code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
