package com.spandev.dating.exception.email;

public class EmailChangeConfirmationCodeExpiredException extends RuntimeException {

    public EmailChangeConfirmationCodeExpiredException(String msg) {

        super(msg);
    }
}
