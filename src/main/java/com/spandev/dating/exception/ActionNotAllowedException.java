package com.spandev.dating.exception;

public class ActionNotAllowedException extends RuntimeException {

    public ActionNotAllowedException(String msg) {

        super(msg);
    }
}
