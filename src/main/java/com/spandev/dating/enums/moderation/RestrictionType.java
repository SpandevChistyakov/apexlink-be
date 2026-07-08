package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum RestrictionType {

    SELF_DELETE(1, "По собственной инициативе", -1),
    BAN(2, "Вечный бан", -1),
    FREEZE_3(3, "На 3 дня", 3),
    FREEZE_7(4, "На 7 дней", 7),
    FREEZE_21(5, "На 21 день", 21);

    private static final Map<Integer, RestrictionType> BY_ID = new HashMap<>();

    public static final List<RestrictionTypeDto> CATEGORIES = new ArrayList<>();

    static {
        for (RestrictionType type : values()) {
            BY_ID.put(type.id, type);
            CATEGORIES.add(new RestrictionTypeDto(type.id, type.name, type.days));
        }
    }

    private final Integer id;

    private final String name;

    @Getter
    private final int days;

    RestrictionType(Integer id, String name, int days) {

        this.id = id;
        this.name = name;
        this.days = days;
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

        private final int days;

        public RestrictionTypeDto(Integer id, String name, int days) {

            this.id = id;
            this.name = name;
            this.days = days;
        }
    }
}
