package com.spandev.dating.exception.email;

public class EmailChangeTokenExpiredException extends RuntimeException {

    public EmailChangeTokenExpiredException() {

        super();
    }

    public EmailChangeTokenExpiredException(String msg) {

        super(msg);
    }
}
