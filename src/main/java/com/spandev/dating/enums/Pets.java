package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Pets {

    DOG("DOG"),
    CAT("CAT"),
    HOM("HOM"),
    PARROT("PARROT"),
    FISH("FISH"),
    REPTILE("REPTILE"),
    OTHER("OTHER"),
    NO("NO"),
    NOANDDONTWANT("NOANDDONTWANT");

    private final String code;

    Pets(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Pets fromCode(String code) {

        if (code == null) return null;
        for (Pets l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Pets code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
