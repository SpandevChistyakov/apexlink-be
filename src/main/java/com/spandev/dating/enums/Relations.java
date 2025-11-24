package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum Relations {

    FREE(1, "Свободен"),
    OCCUPIED(2, "Занят"),
    MARRIED_LIVE_SEPARATED(3, "В браке, живём порознь"),
    COMPLEX(4, "Всё сложно"),
    NA(9999, "Не указано");

    private static final Map<Integer, Relations> BY_ID = new HashMap<>();

    static {
        for (Relations relation : values()) {
            BY_ID.put(relation.id, relation);
        }
    }

    private final Integer id;

    private final String name;

    Relations(int id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static Relations fromId(Integer id) {

        if (id == null) return null;
        Relations result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Relations ID: " + id);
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
