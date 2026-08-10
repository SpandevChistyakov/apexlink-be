package com.spandev.dating.exception.common;

public class EntityNotFoundException extends RuntimeException {

    public EntityNotFoundException() {

        super();
    }

    public EntityNotFoundException(String msg) {

        super(msg);
    }
}
