package com.spandev.dating.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public enum AccessType {

    APP_USER(1, "Пользователь"),
    MODERATOR(2, "Модератор"),
    SUPPORT(3, "Поддержка"),
    ADMIN(4, "Администратор"),
    SUPER_ADMIN(5, "Главный администратор");

    private static final Map<Integer, AccessType> BY_ID = new HashMap<>();

    static {
        for (AccessType accessType : values()) {
            BY_ID.put(accessType.id, accessType);
        }
    }

    private final Integer id;
    private final String name;

    AccessType(Integer id, String name) {
        this.id = id;
        this.name = name;
    }

    @JsonCreator
    public static AccessType fromId(Integer id) {
        if (id == null) return null;
        AccessType result = BY_ID.get(id);
        if (result == null) {
            throw new IllegalArgumentException("Неизвестный AccessType ID: " + id);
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

    // ============================================================
    // Иерархия: SUPER_ADMIN > ADMIN > MODERATOR
    // Иерархия: SUPER_ADMIN > ADMIN > SUPPORT
    // APP_USER — вне иерархии
    // ============================================================

    /** Роли с правами модератора и выше */
    private static final Set<AccessType> MODERATOR_AND_ABOVE = EnumSet.of(MODERATOR, ADMIN, SUPER_ADMIN);

    /** Роли с правами поддержки и выше */
    private static final Set<AccessType> SUPPORT_AND_ABOVE = EnumSet.of(SUPPORT, ADMIN, SUPER_ADMIN);

    /** Роли администраторов */
    private static final Set<AccessType> ADMIN_AND_ABOVE = EnumSet.of(ADMIN, SUPER_ADMIN);

    public boolean isAppUser() {
        return this == APP_USER;
    }

    public boolean hasModeratorRights() {
        return MODERATOR_AND_ABOVE.contains(this);
    }

    public boolean hasSupportRights() {
        return SUPPORT_AND_ABOVE.contains(this);
    }

    public boolean hasAdminRights() {
        return ADMIN_AND_ABOVE.contains(this);
    }

    public boolean isSuperAdmin() {
        return this == SUPER_ADMIN;
    }
}