package com.spandev.dating.constant;

public class RedisKey {

    public static final String USER_PHOTO_URL_KEY = "apex:user:photo:url:";

    public static final String LAST_SEEN_ZSET = "apex:last-seen:queue:";

    public static final String LAST_SEEN_VALUE_PREFIX = "apex:last-seen:value:";

    public static final String USER_LIKES_SET = "apex:user:likes-set:";

    public static final String USER_LIKES_STATS = "apex:user:likes-stats:";

    public static final String USER_VIEWS_STATS = "apex:user:views-stats:";

    public static final String USER_FAVORITE_SET = "apex:user:favorite-set:";

    public static final String USER_CHATS_PREVIEW = "apex:user:chats-preview:";

    public static final String FIELDS_MODERATION_STATS = "apex:user:moderation-fields:";

    // Список тех, кого заблокировал пользователь
    public static final String USER_BLACK_LIST = "apex:user:black-list-as-init:";
}
