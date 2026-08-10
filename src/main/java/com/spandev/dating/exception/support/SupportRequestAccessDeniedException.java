package com.spandev.dating.exception.support;

public class SupportRequestAccessDeniedException extends RuntimeException {

    public SupportRequestAccessDeniedException() {

        super();
    }

    public SupportRequestAccessDeniedException(String msg) {

        super(msg);
    }
}
