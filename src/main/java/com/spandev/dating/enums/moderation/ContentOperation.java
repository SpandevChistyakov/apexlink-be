package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum ContentOperation {

    BLOCK(1, "block"),
    UNBLOCK(2, "unblock");

    private static final Map<Integer, ContentOperation> BY_ID = new HashMap<>();

    static {
        for (ContentOperation accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;

    private final String name;

    ContentOperation(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static ContentOperation fromId(Integer id) {

        if (id == null) return null;
        ContentOperation result = BY_ID.get(id);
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
