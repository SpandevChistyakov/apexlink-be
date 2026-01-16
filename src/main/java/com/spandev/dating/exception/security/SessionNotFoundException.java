package com.spandev.dating.exception.security;

public class SessionNotFoundException extends RuntimeException {

    public SessionNotFoundException() {

        super();
    }

    public SessionNotFoundException(String msg) {

        super(msg);
    }
}
