package com.spandev.dating.exception.user;

public class FavoriteLimitReachedException extends RuntimeException {

    public FavoriteLimitReachedException() {

        super();
    }

    public FavoriteLimitReachedException(String msg) {

        super(msg);
    }
}
