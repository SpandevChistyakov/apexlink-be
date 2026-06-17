package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum UserField {

    ABOUT_ME(1, "about_me", "aboutMe", "О себе"),
    ABOUT_PARTNER(2, "about_partner", "aboutPartner", "Кого хочу найти");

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
