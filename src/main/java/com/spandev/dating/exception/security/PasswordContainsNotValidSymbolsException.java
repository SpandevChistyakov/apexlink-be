package com.spandev.dating.exception.security;

public class PasswordContainsNotValidSymbolsException extends RuntimeException {

    public PasswordContainsNotValidSymbolsException(String msg) {

        super(msg);
    }
}
