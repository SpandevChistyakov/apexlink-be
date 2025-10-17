package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Alcohol {

    AGAINST("AGAINST"),
    DONTDRINKNOTMIND("DONTDRINKNOTMIND"),
    DRINKSOMETIMES("DRINKSOMETIMES");

    private final String code;

    Alcohol(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Alcohol fromCode(String code) {

        if (code == null) return null;
        for (Alcohol l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Alcohol code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
