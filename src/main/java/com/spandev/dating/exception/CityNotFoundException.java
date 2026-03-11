package com.spandev.dating.exception;

public class CityNotFoundException extends RuntimeException {

    public CityNotFoundException() {

        super();
    }

    public CityNotFoundException(String msg) {

        super(msg);
    }
}
