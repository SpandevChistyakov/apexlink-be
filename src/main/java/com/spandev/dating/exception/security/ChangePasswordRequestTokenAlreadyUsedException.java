package com.spandev.dating.exception.security;

public class ChangePasswordRequestTokenAlreadyUsedException extends RuntimeException {

    public ChangePasswordRequestTokenAlreadyUsedException() {

        super();
    }

    public ChangePasswordRequestTokenAlreadyUsedException(String msg) {

        super(msg);
    }
}
