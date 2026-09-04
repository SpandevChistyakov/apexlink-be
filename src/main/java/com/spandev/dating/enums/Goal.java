package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.*;

@Getter
public enum Goal {

    SERIOUS(1, "Серьёзные отношения", "Серьёзные отношения", "серьёзных отношений"),
    MARRIAGE(2, "Создание семьи", "Создание семьи", "создания семьи"),
    NA(9999, "Не указано", "Не указано", "Не указано");

    private static final Map<Integer, Goal> BY_ID = new HashMap<>();

    public static final List<GoalDto> CATEGORIES = new ArrayList<>();

    static {
        for (Goal goal : values()) {
            BY_ID.put(goal.id, goal);
            CATEGORIES.add(new GoalDto(goal.id, goal.name, goal.getForSettings(), goal.forWord));
        }
    }

    private final Integer id;

    private final String name;

    private final String forSettings;

    private final String forWord;

    Goal(Integer id, String name, String forSettings, String forWord) {

        this.id = id;
        this.name = name;
        this.forSettings = forSettings;
        this.forWord = forWord;
    }

    @JsonCreator
    public static Goal fromId(Integer id) {

        if (id == null) {
            return null;
        }
        return BY_ID.get(id);
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

    @Override
    public String toString() {

        return name;
    }

    public static boolean hasId(Integer id) {

        for (Goal goal : values()) {

            if (Objects.equals(goal.getId(), id)) return true;
        }
        return false;
    }

    @Getter
    public static class GoalDto {

        private final Integer id;

        private final String name;

        private final String forSettings;

        private final String forWord;

        public GoalDto(Integer id, String name, String forSettings, String forWord) {

            this.id = id;
            this.name = name;
            this.forSettings = forSettings;
            this.forWord = forWord;
        }
    }
}