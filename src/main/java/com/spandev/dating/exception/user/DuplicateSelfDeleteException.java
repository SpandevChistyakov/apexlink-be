package com.spandev.dating.exception.user;

public class DuplicateSelfDeleteException extends RuntimeException {

    public DuplicateSelfDeleteException() {

        super();
    }

    public DuplicateSelfDeleteException(String msg) {

        super(msg);
    }
}
