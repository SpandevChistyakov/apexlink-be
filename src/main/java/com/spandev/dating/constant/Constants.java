package com.spandev.dating.constant;

public final class Constants {

    private Constants() {}

    // ==================== SPRING ====================
    public static final String SPRING = "spring";

    // ==================== USER ====================
    public static final String APP_USER = "ROLE_APP_USER";
    public static final String SUPER_ADMIN = "ROLE_SUPER_ADMIN";
    public static final String ADMIN = "ROLE_ADMIN";
    public static final String MODERATOR = "ROLE_MODERATOR";
    public static final String SUPPORT = "ROLE_SUPPORT";
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 99;

    // ==================== TOKEN ====================
    public static final int CONFIRM_TOKEN_LENGTH = 5;
    public static final int RESERVE_NEW_USER_TOKEN_EXPIRATION_SECONDS = 300;
    public static final int REFRESH_ROTATION_INTERVAL = 86400; // 24 hours

    // ==================== TICKET TYPE====================
    public static final String SUPPORT_TYPE = "SUPPORT";
    public static final String COMPLAINT_TYPE = "COMPLAINT";

    // ==================== USER STATUS ====================
    public static final String ONLINE = "ONLINE";
    public static final String WAS_JUST_ONLINE = "WAS_JUST_ONLINE";
    public static final String WAS_RECENTLY = "WAS_RECENTLY";
    public static final String OFFLINE = "OFFLINE";

    // ==================== IMAGE ====================
    public static final String WEBP = "webp";

    // ==================== AUTH ACTIONS ====================
    public static final String LOGIN_ACTION = "login";
    public static final String REFRESH_TOKEN_ACTION = "refreshToken";

    // ==================== KAFKA TOPICS ====================
    public static final String NOTIFICATION_EVENTS_TOPIC = "notification-events-topic";
    public static final String USER_EVENTS_TOPIC = "user-events-topic";
    public static final String CHAT_MESSAGE_EVENTS_TOPIC = "chat.v1.events.MESSAGE";

    // ==================== EVENTS ====================
    public static final String PROFILE_VIEW_EVENT = "profile-view-event";

    public static final String PROFILE_RECOVERY_TYPE = "profiles";

    public static final long FALLBACK_OFFSET_SECONDS = 7200; // 2 hours
    public static final long ONLINE_THRESHOLD_SECONDS = 300; // 5 minutes
    public static final long JUST_ONLINE_THRESHOLD_SECONDS = 1800; // 30 minutes
    public static final long RECENTLY_THRESHOLD_SECONDS = 3600; // 1 hour

    // ==================== REDIS OPERATIONS ====================
    public static final String ADD = "add";
    public static final String REMOVE = "remove";
    public static final String SET = "set";
    public static final String DELETE = "delete";
    public static final String HASH = "hash";
    public static final String VALUE = "value";

    // ==================== FAVORITE ====================
    public static final int BASE_FAVORITE_CNT = 10;
    public static final int PREMIUM_FAVORITE_CNT = 20;
    public static final String ADD_FAVORITE = "add-favorite";
    public static final String REVOKE_FAVORITE = "revoke-favorite";

    // ==================== MESSAGES ====================
    public static final int MSG_MAX_LENGTH = 2000;
    public static final int CHAT_PAGE_SIZE = 30;
    public static final int CHAT_BAR_PREVIEW_SIZE = 30; // количество превью в боковом баре в интерфейсе чата

    // ==================== TICKETS ====================
    public static final String OPEN = "open";
    public static final String CLOSED = "closed";
    public static final String ALL = "all";

    public static final String APPROVE = "approve";
    public static final String REJECT = "reject";
    public static final String REJECTED = "rejected";
    public static final String CLEAN = "clean";

    public static final String DEFAULT_AVATAR = "default";
    public static final String PHOTO = "Фото";
    public static final String PROFILE = "Профиль";
    public static final String MESSAGE = "Сообщение";
    public static final String OTHER = "Другое";

    // ================== EMAIL EVENT ===================
    public static final String CHANGE_EMAIL = "changeEmail";
    public static final String CHANGE_EMAIL_NOTIFICATION_TO_OLD_EMAIL = "ChangeEmailNotificationToOldMail";
    public static final String CHANGE_PASSWORD_REQUEST = "ChangePasswordRequest";

    // ==================== KAFKA TOPICS ====================
    public static final String PHOTO_EVENTS_TOPIC = "photo-events-topic";

    // ==================== PHOTO EVENTS ====================
    public static final String PHOTO_UPLOADED_EVENT = "photo-uploaded-event";
    public static final String PHOTO_PROCESSED_EVENT = "photo-processed-event";

}