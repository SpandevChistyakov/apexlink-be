package com.spandev.dating.exception.common;

public class ActionNotAllowedException extends RuntimeException {

    public ActionNotAllowedException() {

        super();
    }

    public ActionNotAllowedException(String msg) {

        super(msg);
    }
}
