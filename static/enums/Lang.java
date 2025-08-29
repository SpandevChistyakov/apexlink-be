package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Lang {

    RUSSIAN("RUSSIAN"),
    UKRAINIAN("UKRAINIAN"),
    ENGLISH("ENGLISH"),
    GERMAN("GERMAN"),
    FRENCH("FRENCH"),
    ITALIAN("ITALIAN"),
    SPANISH("SPANISH"),
    PORTUGUESE("PORTUGUESE"),
    ARABIC("ARABIC"),
    HEBREW("HEBREW"),
    KOREAN("KOREAN"),
    CHINESE("CHINESE"),
    JAPANESE("JAPANESE"),
    THAI("THAI"),
    TURKISH("TURKISH"),
    HINDI("HINDI"),
    DUTCH("DUTCH"),
    INDONESIAN("INDONESIAN"),
    SWEDISH("SWEDISH"),
    VIETNAMESE("VIETNAMESE");

    private final String code;

    Lang(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Lang fromCode(String code) {

        if (code == null) return null;
        for (Lang l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Lang code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
