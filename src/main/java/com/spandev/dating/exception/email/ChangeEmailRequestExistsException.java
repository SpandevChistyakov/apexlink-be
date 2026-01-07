package com.spandev.dating.exception.email;

public class ChangeEmailRequestExistsException extends RuntimeException {

    public ChangeEmailRequestExistsException(String msg) {

        super(msg);
    }
}
