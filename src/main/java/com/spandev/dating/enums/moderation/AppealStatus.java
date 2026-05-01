package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum AppealStatus {

    PENDING(1, "pending"),
    RESOLVED(2, "resolved");

    private static final Map<Integer, AppealStatus> BY_ID = new HashMap<>();

    static {
        for (AppealStatus accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;

    private final String name;

    AppealStatus(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static AppealStatus fromId(Integer id) {

        if (id == null) return null;
        AppealStatus result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный AccessType ID: " + id);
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
