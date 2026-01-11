package com.spandev.dating.exception.security;

public class ChangePassRequestIsActiveException extends RuntimeException {

    public ChangePassRequestIsActiveException(String msg) {

        super(msg);
    }
}
