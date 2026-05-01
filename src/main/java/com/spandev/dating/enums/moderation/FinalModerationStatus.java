package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum FinalModerationStatus {

    APPROVED(1, "approved"),
    PENDING(2, "pending"),
    REJECTED(3, "rejected");

    private static final Map<Integer, FinalModerationStatus> BY_ID = new HashMap<>();

    static {
        for (FinalModerationStatus accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;

    private final String name;

    FinalModerationStatus(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static FinalModerationStatus fromId(Integer id) {

        if (id == null) return null;
        FinalModerationStatus result = BY_ID.get(id);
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
