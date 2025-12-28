package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum VideoAnswerType {

    GREETING(1),
    CHOSEN_SUPERPOWER(2),
    TIME_TRAVEL_DESTINATION(3),
    DREAM_DINNER_GUEST(4),
    ONE_RULE_AS_RULER(5);

    private static final Map<Integer, VideoAnswerType> BY_ID = new HashMap<>();

    static {
        for (VideoAnswerType answer : values()) {
            BY_ID.put(answer.id, answer);
        }
    }

    private final Integer id;

    VideoAnswerType(Integer id) {

        this.id = id;
    }

    @JsonCreator
    public static VideoAnswerType fromId(Integer id) {

        if (id == null) return null;
        VideoAnswerType result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный VideoAnswerType ID: " + id);
        }
        return result;
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

}
