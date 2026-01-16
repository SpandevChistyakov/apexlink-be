package com.spandev.dating.exception.security;

public class PasswordNotValidException extends RuntimeException {

    public PasswordNotValidException() {

        super();
    }

    public PasswordNotValidException(String msg) {

        super(msg);
    }
}
