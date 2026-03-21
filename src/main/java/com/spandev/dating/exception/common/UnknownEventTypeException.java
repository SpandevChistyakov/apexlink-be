package com.spandev.dating.exception.common;

public class UnknownEventTypeException extends RuntimeException {

    public UnknownEventTypeException() {

        super();
    }

    public UnknownEventTypeException(String msg) {

        super(msg);
    }
}
