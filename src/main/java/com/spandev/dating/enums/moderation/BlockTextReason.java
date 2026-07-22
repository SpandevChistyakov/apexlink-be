package com.spandev.dating.enums.moderation;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Getter
public enum BlockTextReason {

    OFFENSIVE_CONTENT(1, "Оскорбления", "Текст содержит оскорбления. Пожалуйста, перепишите"),
    SPAM_OR_ADVERTISING(2, "Спам или реклама", "Текст содержит спам или рекламу. Пожалуйста, удалите рекламные сообщения"),
    FRAUD(3, "Мошенничество", "Текст содержит признаки мошенничества"),
    HATE_SPEECH(4, "Оскорбления по pace, полу, религии", "Текст содержит оскорбления по pace, полу, религии"),
    VIOLENCE_OR_THREATS(5, "Насилие или угрозы", "Текст содержит угрозы или призывы к насилию"),
    CONTACT_DATA(6, "Контактные данные", "Текст содержит контактные данные. Пожалуйста, удалите телефон, email или ссылки"),
    ADULT_CONTENT(7, "Контент интимного характера", "Текст содержит контент интимного характера. Такой контент запрещён правилами платформы"),
    OTHER(9999, "Другое", "Текст не соответствует правилам платформы");

    private static final Map<Integer, BlockTextReason> BY_ID = new HashMap<>();

    public static final List<BlockTextReason.BlockTextReasonDto> CATEGORIES = new ArrayList<>();

    static {
        for (BlockTextReason reason : values()) {
            BY_ID.put(reason.id, reason);
            CATEGORIES.add(new BlockTextReason.BlockTextReasonDto(reason.id, reason.name, reason.getDescription()));
        }
    }

    private final Integer id;

    private final String name;

    private final String description;

    BlockTextReason(Integer id, String name, String description) {

        this.id = id;
        this.name = name;
        this.description = description;
    }

    @JsonCreator
    public static BlockTextReason fromId(Integer id) {

        if (id == null) return null;
        BlockTextReason result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный BlockTextReason ID: " + id);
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
    public static class BlockTextReasonDto {

        private final Integer id;

        private final String name;

        private final String description;

        public BlockTextReasonDto(Integer id, String name, String description) {

            this.id = id;
            this.name = name;
            this.description = description;
        }
    }
}