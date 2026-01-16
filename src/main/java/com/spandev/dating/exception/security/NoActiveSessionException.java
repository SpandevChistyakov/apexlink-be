package com.spandev.dating.exception.security;

public class NoActiveSessionException extends RuntimeException {

    public NoActiveSessionException() {

        super();
    }

    public NoActiveSessionException(String msg) {

        super(msg);
    }
}
