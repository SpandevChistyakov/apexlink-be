package com.spandev.dating.exception.security;

public class EmptyPasswordException extends RuntimeException {

    public EmptyPasswordException(String msg) {

        super(msg);
    }
}
