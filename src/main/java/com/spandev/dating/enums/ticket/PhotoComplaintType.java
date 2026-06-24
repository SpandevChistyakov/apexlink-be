package com.spandev.dating.enums.ticket;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum PhotoComplaintType {

    OBSCENE_PHOTO(1, "Непристойное фото"),
    SOMEONE_ELSE_PHOTO(2, "Чужое фото"),
    PHOTO_DESCRIPTION(3, "Описание фото"),
    VIOLENCE_OR_THREATS(4, "Насилие или угрозы"),
    OTHER(9999, "Другое");

    private static final Map<Integer, PhotoComplaintType> BY_ID = new HashMap<>();

    static {
        for (PhotoComplaintType type : values()) {
            BY_ID.put(type.id, type);
        }
    }

    private final Integer id;
    private final String name;

    PhotoComplaintType(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static PhotoComplaintType fromId(Integer id) {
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
}