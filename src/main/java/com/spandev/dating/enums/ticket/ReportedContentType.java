package com.spandev.dating.enums.ticket;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum ReportedContentType {

    PHOTO(1, "Фото"),
    PROFILE(2, "Профиль"),
    MESSAGE(3, "Сообщение");

    public static final Map<Integer, ReportedContentType> BY_ID = new HashMap<>();

    public static final List<ComplaintCategoryDto> CATEGORIES = new ArrayList<>();

    static {
        for (ReportedContentType type : values()) {
            BY_ID.put(type.id, type);
            CATEGORIES.add(new ComplaintCategoryDto(type.id, type.name));
        }
    }

    private final Integer id;

    private final String name;

    ReportedContentType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static ReportedContentType fromId(Integer id) {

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