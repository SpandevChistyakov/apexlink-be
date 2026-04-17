package com.spandev.dating.exception.user;

public class AccountDeactivatedException extends RuntimeException {

    public AccountDeactivatedException() {

        super();
    }

    public AccountDeactivatedException(String msg) {

        super(msg);
    }
}
