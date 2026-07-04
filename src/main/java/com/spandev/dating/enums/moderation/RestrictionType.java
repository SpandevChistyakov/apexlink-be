package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum RestrictionType {

    SELF_DELETE(1, "По собственной инициативе"),
    BAN(2, "Вечный бан"),
    FREEZE_3(3, "На 3 дня"),
    FREEZE_7(4, "На 7 дней"),
    FREEZE_21(5, "На 21 день");

    private static final Map<Integer, RestrictionType> BY_ID = new HashMap<>();

    public static final List<RestrictionTypeDto> CATEGORIES = new ArrayList<>();

    static {
        for (RestrictionType type : values()) {
            BY_ID.put(type.id, type);
            CATEGORIES.add(new RestrictionTypeDto(type.id, type.name));
        }
    }

    private final Integer id;

    private final String name;

    RestrictionType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static RestrictionType fromId(Integer id) {

        if (id == null) return null;
        RestrictionType result = BY_ID.get(id);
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

    @Getter
    public static class RestrictionTypeDto {

        private final Integer id;

        private final String name;

        public RestrictionTypeDto(Integer id, String name) {

            this.id = id;
            this.name = name;
        }
    }
}
