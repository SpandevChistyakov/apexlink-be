package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum AccessType {

    APP_USER(1, "пользователь"),
    MODERATOR(2, "модератор"),
    SUPPORT(3, "поддержка"),
    ADMIN(4, "админ"),
    SUPER_ADMIN(5, "супер админ");

    private static final Map<Integer, AccessType> BY_ID = new HashMap<>();

    static {
        for (AccessType accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;

    private final String name;

    AccessType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static AccessType fromId(Integer id) {

        if (id == null) return null;
        AccessType result = BY_ID.get(id);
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
