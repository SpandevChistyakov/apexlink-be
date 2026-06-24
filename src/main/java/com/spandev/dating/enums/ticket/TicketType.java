package com.spandev.dating.enums.ticket;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum TicketType {

    COMPLAINT(1, "Жалоба"),
    SUPPORT(2, "Обращение в поддержку");

    private static final Map<Integer, TicketType> BY_ID = new HashMap<>();

    static {
        for (TicketType type : values()) {
            BY_ID.put(type.id, type);
        }
    }

    private final Integer id;

    private final String name;

    TicketType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static TicketType fromId(Integer id) {

        if (id == null) {
            return null;
        }
        return BY_ID.get(id);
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