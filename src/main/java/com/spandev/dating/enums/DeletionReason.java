package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum DeletionReason {

    USER_REQUEST(1, "По собственной инициативе"),
    SPAM_ACCOUNT(2, "Спам-аккаунт"),
    FAKE_ACCOUNT(3, "Фейковый аккаунт"),
    INAPPROPRIATE_BEHAVIOR(4, "Неподобающее поведение"),
    UNDERAGE(5, "Несовершеннолетний"),
    DUPLICATE_ACCOUNT(6, "Повторный аккаунт"),

    // устанавливается только в шедулере после периода неактивности
    // модератор не может установить DeletionReason.NO_ACTIVITY
    NO_ACTIVITY(7, "Отсутствие активности");

    private static final Map<Integer, DeletionReason> BY_ID = new HashMap<>();

    public static final List<DeletionReasonDto> CATEGORIES = new ArrayList<>();

    static {
        for (DeletionReason reason : values()) {
            BY_ID.put(reason.id, reason);
            CATEGORIES.add(new DeletionReasonDto(reason.id, reason.name));
        }
    }

    private final Integer id;

    private final String name;

    DeletionReason(Integer id, String name) {

        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static DeletionReason fromId(Integer id) {

        if (id == null) return null;
        DeletionReason result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный DeletionReason ID: " + id);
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
    public static class DeletionReasonDto {

        private final Integer id;

        private final String name;

        public DeletionReasonDto(Integer id, String name) {

            this.id = id;
            this.name = name;
        }
    }
}
