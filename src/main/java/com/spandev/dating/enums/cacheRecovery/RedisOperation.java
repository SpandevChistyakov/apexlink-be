package com.spandev.dating.enums.cacheRecovery;

public enum RedisOperation {

    ADD,
    REMOVE,
    SET,
    DELETE;

    public String getOpType() {

        return this.name().toLowerCase();
    }

    public static RedisOperation fromString(String type) {

        try {
            return RedisOperation.valueOf(type.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown RedisOpsFor: " + type);
        }
    }
}
