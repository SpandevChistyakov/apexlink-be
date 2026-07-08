package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum Operation {

    BLOCK(1, "block"),
    UNBLOCK(2, "unblock");

    private static final Map<Integer, Operation> BY_ID = new HashMap<>();

    static {
        for (Operation accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;

    private final String name;

    Operation(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Operation fromId(Integer id) {

        if (id == null) return null;
        Operation result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный ContentOperation ID: " + id);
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
