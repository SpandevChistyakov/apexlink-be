package com.spandev.dating.exception;

public class TokenExpiredException extends RuntimeException {

    public TokenExpiredException(String msg) {

        super(msg);
    }
}
