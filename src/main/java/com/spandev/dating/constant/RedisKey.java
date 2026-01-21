package com.spandev.dating.constant;

public class RedisKey {

    public static final String USER_PHOTO_URL_KEY = "apex:user:photo:url:";

    public static final String USER_FULL_PHOTO_URL_KEY = "apex:user:full-photo:url:";

    public static final String USER_VIDEO_URL_KEY = "apex:user:video:";

    public static final String LAST_SEEN_KEY = "apex:user:last-seen:";

    public static final String LAST_SEEN_ZSET = "apex:last_seen:queue";

    public static final String LAST_SEEN_VALUE_PREFIX = "apex:last_seen:value:";

}
