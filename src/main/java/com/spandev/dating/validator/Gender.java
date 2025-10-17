package com.spandev.dating.validator;

import lombok.Getter;

@Getter
public enum Gender {
    FEMALE("f"),
    MALE("m");

    private final String value;

    Gender(String value) {
        this.value = value;
    }

    public static Gender fromValue(String value) {
        if (value == null) return null;

        for (Gender gender : values()) {
            if (gender.value.equals(value.toLowerCase())) {
                return gender;
            }
        }
        return null;
    }

    public static boolean isValid(String value) {
        return fromValue(value) != null;
    }
}