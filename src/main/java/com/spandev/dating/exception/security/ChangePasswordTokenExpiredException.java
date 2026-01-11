package com.spandev.dating.exception.security;

public class ChangePasswordTokenExpiredException extends RuntimeException {

    public ChangePasswordTokenExpiredException() {

        super();
    }

    public ChangePasswordTokenExpiredException(String msg) {

        super(msg);
    }
}
