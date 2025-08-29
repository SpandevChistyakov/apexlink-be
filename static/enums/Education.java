package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Education {

    SREDNEE("SREDNEE"),
    SREDNESPEC("SREDNESPEC"),
    STUDENT("STUDENT"),
    NOTFULLUNIVERSITY("NOTFULLUNIVERSITY"),
    UNIVERSITY("UNIVERSITY"),
    SEVERALUNIVERSITY("SEVERALUNIVERSITY");

    private final String code;

    Education(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Education fromCode(String code) {

        if (code == null) return null;
        for (Education l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Education code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
