package com.spandev.dating.exception.photo;

public class UserHasNoPhotoException extends RuntimeException {

    public UserHasNoPhotoException() {

        super();
    }

    public UserHasNoPhotoException(String msg) {

        super(msg);
    }
}
