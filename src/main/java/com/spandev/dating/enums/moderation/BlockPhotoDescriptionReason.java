package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum BlockPhotoDescriptionReason {

    OFFENSIVE_CONTENT(1, "Оскорбления", "Описание фото содержит оскорбления. Пожалуйста, перепишите"),
    SPAM_OR_ADVERTISING(2, "Спам или реклама", "Описание фото содержит спам или рекламу. Пожалуйста, удалите рекламные сообщения"),
    FRAUD(3, "Мошенничество", "Описание фото содержит признаки мошенничества"),
    HATE_SPEECH(4, "Оскорбления по pace, полу, религии", "Описание фото содержит оскорбления по pace, полу, религии"),
    VIOLENCE_OR_THREATS(5, "Насилие или угрозы", "Описание фото содержит угрозы или призывы к насилию"),
    CONTACT_DATA(6, "Контактные данные", "Описание фото содержит контактные данные. Пожалуйста, удалите телефон, email или ссылки"),
    ADULT_CONTENT(7, "Контент интимного характера", "Описание фото содержит контент интимного характера. Такой контент запрещён правилами платформы"),
    OTHER(9999, "Другое", "Описание фото не соответствует правилам платформы");

    private static final Map<Integer, BlockPhotoDescriptionReason> BY_ID = new HashMap<>();

    public static final List<BlockPhotoDescriptionReasonDto> CATEGORIES = new ArrayList<>();

    static {
        for (BlockPhotoDescriptionReason reason : values()) {
            BY_ID.put(reason.id, reason);
            CATEGORIES.add(new BlockPhotoDescriptionReasonDto(reason.id, reason.name, reason.description));
        }
    }

    private final Integer id;

    private final String name;

    private final String description;

    BlockPhotoDescriptionReason(Integer id, String name, String description) {

        this.id = id;
        this.name = name;
        this.description = description;
    }

    @JsonCreator
    public static BlockPhotoDescriptionReason fromId(Integer id) {

        if (id == null) return null;
        BlockPhotoDescriptionReason result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный BlockPhotoDescriptionReason ID: " + id);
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

    @Getter
    public static class BlockPhotoDescriptionReasonDto {

        private final Integer id;

        private final String name;

        private final String description;

        public BlockPhotoDescriptionReasonDto(Integer id, String name, String description) {

            this.id = id;
            this.name = name;
            this.description = description;
        }
    }
}