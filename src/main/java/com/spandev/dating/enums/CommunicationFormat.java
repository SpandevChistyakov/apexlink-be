package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum CommunicationFormat {

    MESSAGES(1, "Сообщения (в чате)"),
    CALLS(2, "Звонки (по телефону или в мессенджере)"),
    MEETINGS(3, "Встречи (сразу вживую)"),
    NA(9999, "Не указано");

    private static final Map<Integer, CommunicationFormat> BY_ID = new HashMap<>();

    static {
        for (CommunicationFormat alcohol : values()) {
            BY_ID.put(alcohol.id, alcohol);
        }
    }

    private final Integer id;

    private final String name;

    CommunicationFormat(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static CommunicationFormat fromId(Integer id) {

        if (id == null) return null;
        CommunicationFormat result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный CommunicationFormat ID: " + id);
        }
        return result;
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

    @Override
    public String toString() {

        return name;
    }

}
