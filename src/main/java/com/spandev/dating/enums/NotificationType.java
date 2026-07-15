package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum NotificationType {

    PROFILE_VERIFIED(1, "Профиль прошёл верификацию"),
    PROFILE_VERIFICATION_LOST(2, "Удалено последнее верифицированное фото. Профиль неверифицирован"),
    PROFILE_BLOCKED(3, "Профиль заблокирован"),
    PROFILE_UNBLOCKED(4, "Блокировка снята, профиль снова активен"),
    TEXT_ABOUT_ME_APPROVED(5, "Текст «О себе» прошёл модерацию"),
    TEXT_ABOUT_PARTNER_APPROVED(6, "Текст «Кого хочу найти» прошёл модерацию"),
    TEXT_ABOUT_ME_REJECTED(7, "Текст «О себе» отклонён модерацией"),
    TEXT_ABOUT_PARTNER_REJECTED(8, "Текст «Кого хочу найти» отклонён модерацией"),
    PHOTO_REJECTED(9, "Фото отклонено модерацией"),
    PHOTO_DESCRIPTION_REJECTED(10, "Описание фото отклонено модерацией"),
    PHOTO_APPROVED(11, "Фото прошло модерацию"),
    SUBSCRIPTION_EXPIRING(12, "Подписка истекает");

    private static final Map<Integer, NotificationType> BY_ID = new HashMap<>();

    static {
        for (NotificationType type : values()) {
            BY_ID.put(type.id, type);
        }
    }

    private final Integer id;

    private final String name;

    NotificationType(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static NotificationType fromId(Integer id) {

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