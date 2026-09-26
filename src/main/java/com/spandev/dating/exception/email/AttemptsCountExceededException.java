package com.spandev.dating.exception.email;

public class AttemptsCountExceededException extends RuntimeException {

    public AttemptsCountExceededException(String msg) {

        super(msg);
    }
}
