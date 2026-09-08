package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.HashMap;
import java.util.Map;

@Getter
public enum NotificationType {

    PROFILE_VERIFIED(1, "Профиль прошёл верификацию"),
    PROFILE_VERIFICATION_LOST(2, "Удалено последнее верифицированное фото или требуется повторная проверка liveness check. Профиль неверифицирован"),
    PROFILE_BLOCKED_BAN(3, "Профиль заблокирован без возможности восстановления"),
    PROFILE_BLOCKED_3(4, "Профиль заблокирован на 3 дня"),
    PROFILE_BLOCKED_7(5, "Профиль заблокирован на 7 дней"),
    PROFILE_BLOCKED_21(6, "Профиль заблокирован на 21 день"),
    PROFILE_UNBLOCKED(7, "Блокировка снята, профиль снова активен"),
    TEXT_ABOUT_ME_APPROVED(8, "Текст «О себе» прошёл модерацию"),
    TEXT_ABOUT_PARTNER_APPROVED(9, "Текст «Кого хочу найти» прошёл модерацию"),
    TEXT_ABOUT_ME_REJECTED(10, "Текст «О себе» отклонён модерацией"),
    TEXT_ABOUT_PARTNER_REJECTED(11, "Текст «Кого хочу найти» отклонён модерацией"),
    PHOTO_REJECTED(12, "Фото отклонено модерацией"),
    PHOTO_DESCRIPTION_REJECTED(13, "Описание фото отклонено модерацией"),
    PHOTO_APPROVED(14, "Фото прошло модерацию"),
    VIDEO_APPROVED(15, "Видео прошло модерацию"),
    VIDEO_REJECTED(16, "Видео отклонено модерацией"),
    SUBSCRIPTION_EXPIRING(17, "Подписка истекает"),
    VERIFICATION_PHOTO_REJECTED(18, "Фото для верификации не прошло проверку");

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