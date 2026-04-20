package com.spandev.dating.exception.message;

public class MessageTooLongException extends RuntimeException {

    public MessageTooLongException() {

        super();
    }

    public MessageTooLongException(String msg) {

        super(msg);
    }
}
