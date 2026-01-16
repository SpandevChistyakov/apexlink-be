package com.spandev.dating.exception.security;

public class RefreshTokenInvalidFormatException extends RuntimeException {

    public RefreshTokenInvalidFormatException() {

        super();
    }

    public RefreshTokenInvalidFormatException(String msg) {

        super(msg);
    }
}
