package com.spandev.dating.exception.ticket;

public class WrongTicketTypeException extends RuntimeException {

    public WrongTicketTypeException() {

        super();
    }

    public WrongTicketTypeException(String msg) {

        super(msg);
    }
}
