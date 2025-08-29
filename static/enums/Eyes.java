package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Eyes {

    BROWN("BROWN"),
    GRAY("GRAY"),
    BLUE("BLUE"),
    GREEN("GREEN");

    private final String code;

    Eyes(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Eyes fromCode(String code) {

        if (code == null) return null;
        for (Eyes l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Eyes code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
