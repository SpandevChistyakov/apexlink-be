package com.spandev.dating.exception.security;

public class InvalidTokenException extends RuntimeException {

    public InvalidTokenException() {

        super();
    }

    public InvalidTokenException(String msg) {

        super(msg);
    }
}
