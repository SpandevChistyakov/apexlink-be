package com.spandev.dating.exception.security;

public class PasswordNotCorrectException extends RuntimeException {

    public PasswordNotCorrectException(String msg) {

        super(msg);
    }
}
