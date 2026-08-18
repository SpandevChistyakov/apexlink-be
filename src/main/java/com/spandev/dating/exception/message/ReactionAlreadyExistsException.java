package com.spandev.dating.exception.message;

public class ReactionAlreadyExistsException extends RuntimeException {

    public ReactionAlreadyExistsException() {

        super();
    }

    public ReactionAlreadyExistsException(String msg) {

        super(msg);
    }
}
