package com.spandev.dating.exception.security;

public class PasswordNotCorrectException extends RuntimeException {

    public PasswordNotCorrectException() {

        super();
    }

    public PasswordNotCorrectException(String msg) {

        super(msg);
    }
}
