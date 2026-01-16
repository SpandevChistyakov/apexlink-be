package com.spandev.dating.exception.security;

public class BadCredentialsException extends RuntimeException {

    public BadCredentialsException() {

        super();
    }

    public BadCredentialsException(String msg) {

        super(msg);
    }
}
