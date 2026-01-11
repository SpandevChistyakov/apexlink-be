package com.spandev.dating.exception.security;

public class PasswordNotValidException extends RuntimeException {

    public PasswordNotValidException(String msg) {

        super(msg);
    }
}
