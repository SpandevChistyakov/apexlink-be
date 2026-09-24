package com.spandev.dating.exception.registration;

public class InvalidConfirmationCodeException extends RuntimeException {

    public InvalidConfirmationCodeException(String msg) {

        super(msg);
    }
}
