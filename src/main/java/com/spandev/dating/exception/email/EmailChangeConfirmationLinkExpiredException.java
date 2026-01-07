package com.spandev.dating.exception.email;

public class EmailChangeConfirmationLinkExpiredException extends RuntimeException {

    public EmailChangeConfirmationLinkExpiredException(String msg) {

        super(msg);
    }
}
