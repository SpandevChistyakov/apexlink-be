package com.spandev.dating.exception.message;

public class MessageReactionLimitReachedException extends RuntimeException {

    public MessageReactionLimitReachedException() {

        super();
    }

    public MessageReactionLimitReachedException(String msg) {

        super(msg);
    }
}
