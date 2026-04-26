package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum DeletionReason {

    USER_REQUEST(1, "по собственной инициативе"), // Сам удалил
    ADMIN_BAN(2, "забанен модератором"),          // Забанен модератором
    SPAM(3, "спам аккаунт"),                      // Спам-аккаунт
    FAKE_ACCOUNT(4, "фейковый аккаунт");          // Фейковый аккаунт

    private static final Map<Integer, DeletionReason> BY_ID = new HashMap<>();

    static {
        for (DeletionReason reason : values()) {
            BY_ID.put(reason.id, reason);
        }
    }

    private final Integer id;

    private final String name;

    DeletionReason(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static DeletionReason fromId(Integer id) {

        if (id == null) return null;
        DeletionReason result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный DeletionReason ID: " + id);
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
