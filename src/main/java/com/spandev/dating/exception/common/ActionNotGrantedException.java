package com.spandev.dating.exception.common;

public class ActionNotGrantedException extends RuntimeException {

    public ActionNotGrantedException() {

        super();
    }

    public ActionNotGrantedException(String msg) {

        super(msg);
    }
}
