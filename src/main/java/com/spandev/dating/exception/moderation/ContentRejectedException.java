package com.spandev.dating.exception.moderation;

import lombok.Getter;

@Getter
public class ContentRejectedException extends RuntimeException {

    private final String fieldName;

    private final Double score;

    private final String reason;

    public ContentRejectedException(String fieldName, Double score, String reason) {

        super("Content rejected for field: " + fieldName);
        this.fieldName = fieldName;
        this.score = score;
        this.reason = reason;
    }
}
