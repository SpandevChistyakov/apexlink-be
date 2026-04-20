package com.spandev.dating.exception.message;

public class SelfMessageException extends RuntimeException {

    public SelfMessageException() {

        super();
    }

    public SelfMessageException(String msg) {

        super(msg);
    }
}
