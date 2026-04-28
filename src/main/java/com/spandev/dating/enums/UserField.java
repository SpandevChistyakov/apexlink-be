package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.HashMap;
import java.util.Map;

public enum UserField {

    ABOUT_ME(1, "О себе"),
    ABOUT_PARTNER(2, "Кого хочу найти"),

    // Поля автопортрета
    HOBBIES(3, "Любимые занятия"),
    WEEKEND_IDEAL(4, "Идеальные выходные"),
    CULTURAL_TASTE(5, "Что вас вдохновляет (кино, музыка, книги)"),
    CURRENT_DREAM(6, "О чем мечтаете"),
    WORK_PASSION(7, "Что вас вдохновляет в работе (главном занятии)"),
    CHOSEN_SUPER_POWER(8, "Сверхспособность"),
    TIME_TRAVEL_DESTINATION(9, "Машина времени: пункт назначения"),
    DREAM_DINNER_GUEST(10, "Разговор с любым человеком, когда-либо жившим на земле"),
    ONE_RULE_AS_RULER(11, "Если бы вы были правителем...");

    private static final Map<Integer, UserField> BY_ID = new HashMap<>();

    static {
        for (UserField field : values()) {
            BY_ID.put(field.id, field);
        }
    }

    private final Integer id;

    private final String name;

    UserField(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static UserField fromId(Integer id) {

        if (id == null) return null;
        UserField result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный UserField ID: " + id);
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
