package com.spandev.dating.enums.ticket;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum TicketStatus {

    OPEN(1, "Открыт"),
    IN_PROGRESS(2, "В работе"),
    WAITING_FOR_USER(3, "Ожидает ответа пользователя"),
    CLOSED(4, "Закрыт");

    public static Map<Integer, TicketStatus> getById() {

        return BY_ID;
    }

    private static final Map<Integer, TicketStatus> BY_ID = new HashMap<>();

    static {
        for (TicketStatus type : values()) {
            BY_ID.put(type.id, type);
        }
    }

    private final Integer id;

    private final String name;

    TicketStatus(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static TicketStatus fromId(Integer id) {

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