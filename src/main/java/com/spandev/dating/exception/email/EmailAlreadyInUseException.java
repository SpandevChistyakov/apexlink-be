package com.spandev.dating.exception.email;

public class EmailAlreadyInUseException extends RuntimeException {

    public EmailAlreadyInUseException(String msg) {

        super(msg);
    }
}
