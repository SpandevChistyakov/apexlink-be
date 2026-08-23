package com.spandev.dating.enums.ticket;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum MessageComplaintType {

    OFFENSIVE_CONTENT(1, "Оскорбление"),
    SPAM_OR_ADVERTISING(2, "Спам или реклама"),
    FRAUD(3, "Мошенничество"),
    ADULT_CONTENT(4, "Контент интимного характера"),
    OBSCENE_PROPOSAL(5, "Непристойное предложение"),
    VIOLENCE_OR_THREATS(6, "Насилие или угрозы"),
    OTHER(9999, "Другое");

    private static final Map<Integer, MessageComplaintType> BY_ID = new HashMap<>();

    public static final List<ComplaintCategoryDto> CATEGORIES = new ArrayList<>();

    static {
        for (MessageComplaintType type : values()) {
            BY_ID.put(type.id, type);
            CATEGORIES.add(new ComplaintCategoryDto(type.id, type.name));
        }
    }

    private final Integer id;

    private final String name;

    MessageComplaintType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static MessageComplaintType fromId(Integer id) {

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