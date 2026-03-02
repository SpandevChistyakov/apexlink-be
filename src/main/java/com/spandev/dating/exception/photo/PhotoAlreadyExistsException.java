package com.spandev.dating.exception.photo;

public class PhotoAlreadyExistsException extends RuntimeException {

    public PhotoAlreadyExistsException() {

        super();
    }

    public PhotoAlreadyExistsException(String msg) {

        super(msg);
    }
}
