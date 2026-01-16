package com.spandev.dating.exception.security;

public class RefreshTokenExpiredException extends RuntimeException {

    public RefreshTokenExpiredException() {

        super();
    }

    public RefreshTokenExpiredException(String msg) {

        super(msg);
    }
}
