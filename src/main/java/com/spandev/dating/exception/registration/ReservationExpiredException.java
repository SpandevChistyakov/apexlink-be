package com.spandev.dating.exception.registration;

public class ReservationExpiredException extends RuntimeException{

    public ReservationExpiredException(String msg) {

        super(msg);
    }
}
