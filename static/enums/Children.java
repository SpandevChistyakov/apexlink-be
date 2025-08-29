package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Children {

    NOANDDONTWANT("NOANDDONTWANT"),
    NOANDWANTWITHOUT("NOANDWANTWITHOUT"),
    MBINFUTURE("MBINFUTURE"),
    YESBUTNOMORE("YESBUTNOMORE"),
    YESANDWANTMORE("YESANDWANTMORE");

    private final String code;

    Children(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Children fromCode(String code) {

        if (code == null) return null;
        for (Children l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Children code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
