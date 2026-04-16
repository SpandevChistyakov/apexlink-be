package com.spandev.dating.enums;

public enum DeletionReason {
    USER_REQUEST,   // Сам удалил
    ADMIN_BAN,      // Забанен модератором
    SPAM,           // Спам-аккаунт
    FAKE_ACCOUNT    // Фейковый профиль
}
