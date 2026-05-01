package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum UserField {

    ABOUT_ME(1, "about_me", "aboutMe", "О себе"),
    ABOUT_PARTNER(2, "about_partner", "aboutPartner", "Кого хочу найти"),

    // Поля автопортрета
    HOBBIES(3, "hobbies", "hobbies", "Любимые занятия"),
    WEEKEND_IDEAL(4, "weekend_ideal", "weekendIdeal", "Идеальные выходные"),
    CULTURAL_TASTE(5, "cultural_taste", "culturalTaste", "Что вас вдохновляет (кино, музыка, книги)"),
    CURRENT_DREAM(6, "current_dream", "currentDream", "О чем мечтаете"),
    WORK_PASSION(7, "work_passion", "workPassion", "Что вас вдохновляет в работе (главном занятии)"),
    CHOSEN_SUPER_POWER(8, "chosen_super_power", "chosenSuperPower", "Сверхспособность"),
    TIME_TRAVEL_DESTINATION(9, "time_travel_destination", "timeTravelDestination", "Машина времени: пункт назначения"),
    DREAM_DINNER_GUEST(10, "dream_dinner_guest", "dreamDinnerGuest", "Разговор с любым человеком, когда-либо жившим на земле"),
    ONE_RULE_AS_RULER(11, "one_rule_as_ruler", "oneRuleAsRuler", "Если бы вы были правителем...");

    private static final Map<Integer, UserField> BY_ID = new HashMap<>();

    static {
        for (UserField field : values()) {
            BY_ID.put(field.id, field);
        }
    }

    private final Integer id;

    private final String snakeName;

    private final String camelName;

    private final String description;

    UserField(Integer id, String snakeName, String camelName, String description) {

        this.id = id;
        this.snakeName = snakeName;
        this.camelName = camelName;
        this.description = description;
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

    public static UserField fromSnakeName(String snakeName) {

        for (UserField uf : values()) {
            if (uf.getSnakeName().equalsIgnoreCase(snakeName)) return uf;
        }
        throw new IllegalArgumentException("Unknown field name: " + snakeName);
    }

    public static UserField fromCamelName(String camelName) {

        for (UserField uf : values()) {
            if (uf.getCamelName().equalsIgnoreCase(camelName)) return uf;
        }
        throw new IllegalArgumentException("Unknown field name: " + camelName);
    }

    @JsonValue
    public Integer getId() {

        return id;
    }

    @Override
    public String toString() {

        return snakeName;
    }

}
