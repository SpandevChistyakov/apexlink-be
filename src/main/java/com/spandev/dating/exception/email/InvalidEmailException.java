package com.spandev.dating.exception.email;

public class InvalidEmailException extends RuntimeException {

    public InvalidEmailException(String msg) {

        super(msg);
    }
}
