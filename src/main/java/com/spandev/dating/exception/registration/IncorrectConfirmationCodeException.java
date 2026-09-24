package com.spandev.dating.exception.registration;

public class IncorrectConfirmationCodeException extends RuntimeException {

    public IncorrectConfirmationCodeException() {

        super();
    }

    public IncorrectConfirmationCodeException(String msg) {

        super(msg);
    }
}
