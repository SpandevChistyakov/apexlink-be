package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Relations {

    FREE("FREE"),
    OCCUPIED("OCCUPIED"),
    MARRIED("MARRIED"),
    COMPLEX("COMPLEX");

    private final String code;

    Relations(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static Relations fromCode(String code) {

        if (code == null) return null;
        for (Relations l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный Relations code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
