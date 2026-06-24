package com.spandev.dating.enums.ticket;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum ProfileComplaintType {

    OBSCENE_PHOTO(1, "Непристойное фото"),
    OFFENSIVE_CONTENT(2, "Оскорбительное содержание"),
    SPAM_OR_ADVERTISING(3, "Спам или реклама"),
    SOMEONE_ELSE_PHOTO(4, "Чужое фото"),
    FRAUD(5, "Мошенничество"),
    HATE_SPEECH(6, "Оскорбления по pace, полу, религии"),
    FAKE_PROFILE(7, "Фейковый профиль"),
    VIOLENCE_OR_THREATS(8, "Насилие или угрозы"),
    OTHER(9999, "Другое");

    public static final Map<Integer, ProfileComplaintType> BY_ID = new HashMap<>();
    public static final List<ComplaintCategoryDto> CATEGORIES = new ArrayList<>();

    static {
        for (ProfileComplaintType type : values()) {
            BY_ID.put(type.id, type);
            CATEGORIES.add(new ComplaintCategoryDto(type.id, type.name));
        }
    }

    private final Integer id;
    private final String name;

    ProfileComplaintType(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static ProfileComplaintType fromId(Integer id) {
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

    // DTO для ответа
    @Getter
    public static class ComplaintCategoryDto {
        private final Integer id;
        private final String name;

        public ComplaintCategoryDto(Integer id, String name) {
            this.id = id;
            this.name = name;
        }
    }
}