package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum BlockPhotoReason {

    OBSCENE_PHOTO(1, "Непристойное фото", "Фото содержит непристойный контент. Загрузите другое фото"),
    SOMEONE_ELSE_PHOTO(2, "Чужое фото", "Фото не прошло проверку подлинности. Загрузите своё фото"),
    VIOLENCE_OR_THREATS(3, "Насилие или угрозы", "Фото содержит сцены насилия или угрозы"),
    SPAM_OR_ADVERTISING(4, "Спам или реклама", "Фото содержит рекламу или ссылки. Загрузите фото без рекламы"),
    CONTACT_DATA(5, "Контактные данные", "Фото содержит контактные данные. Пожалуйста, удалите телефон, email или ссылки"),
    OTHER(9999, "Другое", "Фото не соответствует правилам платформы");

    private static final Map<Integer, BlockPhotoReason> BY_ID = new HashMap<>();

    public static final List<BlockPhotoReasonDto> CATEGORIES = new ArrayList<>();

    static {
        for (BlockPhotoReason reason : values()) {
            BY_ID.put(reason.id, reason);
            CATEGORIES.add(new BlockPhotoReasonDto(reason.id, reason.name, reason.description));
        }
    }

    private final Integer id;

    private final String name;

    private final String description;

    BlockPhotoReason(Integer id, String name, String description) {

        this.id = id;
        this.name = name;
        this.description = description;
    }

    @JsonCreator
    public static BlockPhotoReason fromId(Integer id) {

        if (id == null) return null;
        BlockPhotoReason result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный BlockPhotoReason ID: " + id);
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
    public static class BlockPhotoReasonDto {

        private final Integer id;

        private final String name;

        private final String description;

        public BlockPhotoReasonDto(Integer id, String name, String description) {

            this.id = id;
            this.name = name;
            this.description = description;
        }
    }
}