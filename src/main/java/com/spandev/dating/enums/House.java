package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum House {

    KVARTIRA("KVARTIRA"),         // Собственная квартира
    DOM("DOM"),                   // Дом, коттедж
    RENTKVARTIRA("RENTKVARTIRA"), // Снимает квартиру
    RENTROOM("RENTROOM"),         // Снимает комнату
    SRODITELYAMI("SRODITELYAMI"), // Живет с родителями
    BEZDOMA("BEZDOMA");           // Без жилья

    private final String code;

    House(String code) {

        this.code = code;
    }

    @JsonValue
    public String getCode() {

        return code;
    }

    @JsonCreator
    public static House fromCode(String code) {

        if (code == null) return null;
        for (House l : values()) {
            if (l.code.equalsIgnoreCase(code)) return l;
        }
        throw new IllegalArgumentException("Неизвестный House code: " + code);
    }

    @Override
    public String toString() {

        return code;
    }

}
