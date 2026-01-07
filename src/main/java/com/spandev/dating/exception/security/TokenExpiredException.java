package com.spandev.dating.exception.security;

public class TokenExpiredException extends RuntimeException {

    public TokenExpiredException(String msg) {

        super(msg);
    }
}
