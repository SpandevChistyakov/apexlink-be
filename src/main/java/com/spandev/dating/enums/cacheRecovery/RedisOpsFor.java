package com.spandev.dating.enums.cacheRecovery;

public enum RedisOpsFor {

    SET,
    HASH,
    VALUE;

    public String getOpsForType() {

        return this.name().toLowerCase();
    }

    public static RedisOpsFor fromString(String type) {

        try {
            return RedisOpsFor.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown RedisOpsFor: " + type);
        }
    }
}
