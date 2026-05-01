package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum AiModerationVerdict {

    CLEAN(1, "clean"),
    SUSPICIOUS(2, "suspicious"),
    REJECTED(3, "rejected");

    private static final Map<Integer, AiModerationVerdict> BY_ID = new HashMap<>();

    static {
        for (AiModerationVerdict accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;

    private final String name;

    AiModerationVerdict(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static AiModerationVerdict fromId(Integer id) {

        if (id == null) return null;
        AiModerationVerdict result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный AiModerationVerdict ID: " + id);
        }
        return result;
    }

    public static AiModerationVerdict fromCode(String code) {
        if (code == null) return null;
        for (AiModerationVerdict v : values()) {
            if (v.name.equalsIgnoreCase(code)) return v;
        }
        throw new IllegalArgumentException("Unknown AiModerationVerdict code: " + code);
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
