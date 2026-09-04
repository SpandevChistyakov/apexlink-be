package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum Children {

    NONE_AND_DOES_NOT_WANT(1, "Нет, и не хочет", "Нет и не хочу"),
    NONE_AND_SEEKS_WITHOUT_CHILDREN(2, "Нет, и ищет без детей", "Нет, и ищу без детей"),
    POSSIBLE_IN_FUTURE(3, "Возможны в будущем", "Возможны в будущем"),
    HAS_AND_WANTS_MORE(4, "Уже есть, хочет ещё", "Уже есть, хочу ещё"),
    HAS_AND_DOES_NOT_WANT_MORE(5, "Уже есть, больше не хочет", "Уже есть, больше не хочу"),
    NA(9999, "Не указано", "Не указано");

    private static final Map<Integer, Children> BY_ID = new HashMap<>();

    public static final List<ChildrenDto> CATEGORIES = new ArrayList<>();

    static {
        for (Children kid : values()) {
            BY_ID.put(kid.id, kid);
            CATEGORIES.add(new ChildrenDto(kid.id, kid.name, kid.forSettings));
        }
    }

    private final Integer id;

    private final String name;

    private final String forSettings;

    Children(Integer id, String name, String forSettings) {

        this.id = id;
        this.name = name;
        this.forSettings = forSettings;
    }

    @JsonCreator
    public static Children fromId(Integer id) {

        if (id == null) return null;
        Children result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный Children ID: " + id);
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
    public static class ChildrenDto {

        private final Integer id;

        private final String name;

        private final String forSettings;

        public ChildrenDto(Integer id, String name, String forSettings) {

            this.id = id;
            this.name = name;
            this.forSettings = forSettings;
        }
    }

}
