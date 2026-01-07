package com.spandev.dating.exception.user;

public class UserNotFoundException extends RuntimeException {

    public UserNotFoundException(String msg) {

        super(msg);
    }
}
