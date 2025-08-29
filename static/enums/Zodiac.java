package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Zodiac {

    ARIES("ARIES"),
    TAURUS("TAURUS"),
    GEMINI("GEMINI"),
    CANCER("CANCER"),
    LEO("LEO"),
    VIRGO("VIRGO"),
    LIBRA("LIBRA"),
    SCORPIO("SCORPIO"),
    SAGITTARIUS("SAGITTARIUS"),
    CAPRICORN("CAPRICORN"),
    AQUARIUS("AQUARIUS"),
    PISCES("PISCES");

    private final String code;

    Zodiac(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Zodiac fromCode(String code) {

        if (code == null) return null;
        for (Zodiac l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Zodiac code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
