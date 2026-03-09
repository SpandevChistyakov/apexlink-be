package com.spandev.dating.constant;

public final class Constants {

    private Constants() {}

    // ==================== SPRING ====================
    public static final String SPRING = "spring";

    // ==================== USER ====================
    public static final String SIMPLE_USER_ROLE = "ROLE_SIMPLE";
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 99;

    // ==================== TOKEN ====================
    public static final int CONFIRM_TOKEN_LENGTH = 5;
    public static final int RESERVE_NEW_USER_TOKEN_EXPIRATION_SECONDS = 300;
    public static final int REFRESH_ROTATION_INTERVAL = 86400; // 24 hours

    // ==================== USER STATUS ====================
    public static final String ONLINE = "online";
    public static final String WAS_JUST_ONLINE = "was_just_online";
    public static final String WAS_RECENTLY = "was_recently";
    public static final String OFFLINE = "offline";

    // ==================== IMAGE ====================
    public static final String WEBP = "webp";

    // ==================== AUTH ACTIONS ====================
    public static final String LOGIN_ACTION = "login";
    public static final String REFRESH_TOKEN_ACTION = "refreshToken";

    // ==================== KAFKA ====================
    public static final String NOTIFICATION_TOPIC = "notification-topic";
}