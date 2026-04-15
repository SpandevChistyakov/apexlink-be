package com.spandev.dating.exception.user;

public class UserAlreadyFavoriteException extends RuntimeException {

    public UserAlreadyFavoriteException() {

        super();
    }

    public UserAlreadyFavoriteException(String msg) {

        super(msg);
    }
}
