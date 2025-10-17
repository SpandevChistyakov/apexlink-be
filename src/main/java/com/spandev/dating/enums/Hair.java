package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Hair {

    BLOND("BLOND"),
    RUSIE("RUSIE"),
    SHATEN("SHATEN"),
    BLACK("BLACK"),
    RED("RED"),
    SEDIE("SEDIE"),
    MELIROVANNIE("MELIROVANNIE"),
    BRITIY("BRITIY");

    private final String code;

    Hair(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Hair fromCode(String code) {

        if (code == null) return null;
        for (Hair l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Hair code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
