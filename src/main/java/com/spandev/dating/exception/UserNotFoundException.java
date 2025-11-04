package com.spandev.dating.exception;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String msg) {

        super(msg);
    }
}
