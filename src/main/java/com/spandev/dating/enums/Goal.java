package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Goal {

    ROMANCE("ROMANCE"),
    MARRIAGE("MARRIAGE"),
    FRIENDSHIP("FRIENDSHIP"),
    OPEN("OPEN"),
    SERIOUS("SERIOUS"),
    FLIRT("FLIRT");

    private final String code;

    Goal(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Goal fromCode(String code) {

        if (code == null) return null;
        for (Goal l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Goal code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
