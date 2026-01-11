package com.spandev.dating.exception.security;

public class PasswordLengthNotValidException extends RuntimeException {

    public PasswordLengthNotValidException(String msg) {

        super(msg);
    }
}
