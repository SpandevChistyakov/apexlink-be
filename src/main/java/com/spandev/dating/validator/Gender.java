package com.spandev.dating.validator;

import lombok.Getter;

@Getter
public enum Gender {
    FEMALE(2),
    MALE(1);

    private final int value;

    Gender(int value) {

        this.value = value;
    }

    public static Gender fromValue(int value) {

        if (value > 2 || value < 1) return null;

        for (Gender gender : values()) {
            if (gender.value == value) {
                return gender;
            }
        }
        return null;
    }

    public static boolean isValid(int value) {

        return fromValue(value) != null;
    }
}