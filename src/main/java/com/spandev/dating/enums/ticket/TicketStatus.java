package com.spandev.dating.enums.ticket;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum TicketStatus {

    /**
     * PROCESSING - тикет открыт в интерфейсе сотрудника
     * если в это время сотрудник перезагружает страницу (F5, Ctrl+F5),
     * тикет остаётся в статусе PROCESSING на время, отведённое
     * на обработку тикета - app.personal-queue-ttl
     * После этого тикет переводится в статус IN_PROGRESS с обнулением
     * данных о назначенном сотруднике.
     * WAITING_FOR_USER - ожидает ответ от пользователя. После ответа
     * тикет переводится в статус IN_PROGRESS. При этом данные о
     * назначенном сотруднике не удаляются. Тикет переводится в
     * персональную очередь сотрудника. Т.е. IN_PROGRESS + наличие данных
     * о назначенном сотруднике означает, что тикет в персональной очереди.
     * Если сотрудник не отвечает в течение заданного времени, то
     * тикет перекидывается в общую очередь и данные о назначенном сотруднике
     * обнуляются. Если в течение 3х суток пользователь не отвечает,
     * тикет переводится в статус CLOSED
     */

    OPEN(1, "Открыт"),
    IN_PROGRESS(2, "В работе"),
    PROCESSING(3, "В обработке"),
    WAITING_FOR_USER(4, "Ожидает ответа пользователя"),
    CLOSED(5, "Закрыт");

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