package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum HumanModerationVerdict {

    APPROVED(1, "approved"),
    REJECTED(2, "rejected");

    private static final Map<Integer, HumanModerationVerdict> BY_ID = new HashMap<>();

    static {
        for (HumanModerationVerdict accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;

    private final String name;

    HumanModerationVerdict(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static HumanModerationVerdict fromId(Integer id) {

        if (id == null) return null;
        HumanModerationVerdict result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный HumanModerationVerdict ID: " + id);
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
