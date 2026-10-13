package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum PhotoStatus {

    UPLOADING(1, "uploading"),
    UPLOADED(2, "uploaded"),
    PROCESSING(3, "processing"),
    PROCESSED(4, "processed"),
    FAILED(5, "failed");

    private static final Map<Integer, PhotoStatus> BY_ID = new HashMap<>();

    static {
        for (PhotoStatus s : values()) {
            BY_ID.put(s.id, s);
        }
    }

    private final Integer id;

    private final String name;

    PhotoStatus(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static PhotoStatus fromId(Integer id) {

        if (id == null) return null;
        PhotoStatus result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Unknown PhotoStatus ID: " + id);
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