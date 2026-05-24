package com.spandev.dating.exception.user;

public class SelfPunishException extends RuntimeException {

    public SelfPunishException() {

        super();
    }

    public SelfPunishException(String msg) {

        super(msg);
    }
}
