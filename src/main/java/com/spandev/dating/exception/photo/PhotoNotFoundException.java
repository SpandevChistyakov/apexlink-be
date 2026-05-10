package com.spandev.dating.exception.photo;

public class PhotoNotFoundException extends RuntimeException {

    public PhotoNotFoundException() {

        super();
    }

    public PhotoNotFoundException(String msg) {

        super(msg);
    }
}
