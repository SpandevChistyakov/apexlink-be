package com.spandev.dating.exception.ticket;

public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException() {

        super();
    }

    public AccessDeniedException(String msg) {

        super(msg);
    }
}
