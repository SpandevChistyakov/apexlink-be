package com.spandev.dating.exception.security;

public class ChangePasswordTokenNotFoundException extends RuntimeException {

    public ChangePasswordTokenNotFoundException() {

        super();
    }

    public ChangePasswordTokenNotFoundException(String msg) {

        super(msg);
    }
}
