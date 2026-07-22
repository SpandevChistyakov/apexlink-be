package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum BlockVideoReason {

    OBSCENE_CONTENT(1, "Непристойное содержание", "Видео содержит непристойный контент. Загрузите другое видео"),
    SOMEONE_ELSE_VIDEO(2, "Чужое видео", "Видео не прошло проверку подлинности. Загрузите своё видео"),
    VIOLENCE_OR_THREATS(3, "Насилие или угрозы", "Видео содержит сцены насилия или угрозы"),
    OFFENSIVE_CONTENT(4, "Оскорбления", "Видео содержит оскорбления"),
    SPAM_OR_ADVERTISING(5, "Спам или реклама", "Видео содержит спам или рекламу"),
    CONTACT_DATA(6, "Контактные данные", "Видео содержит контактные данные"),
    ADULT_CONTENT(7, "Контент интимного характера", "Видео содержит контент интимного характера. Такой контент запрещён правилами платформы"),
    OTHER(9999, "Другое", "Видео не соответствует правилам платформы");

    private static final Map<Integer, BlockVideoReason> BY_ID = new HashMap<>();

    public static final List<BlockVideoReasonDto> CATEGORIES = new ArrayList<>();

    static {
        for (BlockVideoReason reason : values()) {
            BY_ID.put(reason.id, reason);
            CATEGORIES.add(new BlockVideoReasonDto(reason.id, reason.name, reason.description));
        }
    }

    private final Integer id;

    private final String name;

    private final String description;

    BlockVideoReason(Integer id, String name, String description) {

        this.id = id;
        this.name = name;
        this.description = description;
    }

    @JsonCreator
    public static BlockVideoReason fromId(Integer id) {

        if (id == null) return null;
        BlockVideoReason result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный BlockVideoReason ID: " + id);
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
    public static class BlockVideoReasonDto {

        private final Integer id;

        private final String name;

        private final String description;

        public BlockVideoReasonDto(Integer id, String name, String description) {

            this.id = id;
            this.name = name;
            this.description = description;
        }
    }
}