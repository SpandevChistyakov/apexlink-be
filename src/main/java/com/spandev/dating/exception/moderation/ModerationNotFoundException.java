package com.spandev.dating.exception.moderation;

import lombok.Getter;

@Getter
public class ModerationNotFoundException extends RuntimeException {

    public ModerationNotFoundException() {

        super();
    }

    public ModerationNotFoundException(String msg) {

        super(msg);
    }
}
