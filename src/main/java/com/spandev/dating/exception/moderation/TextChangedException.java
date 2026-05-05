package com.spandev.dating.exception.moderation;

import lombok.Getter;

@Getter
public class TextChangedException extends RuntimeException {

    public TextChangedException() {

        super();
    }

    public TextChangedException(String msg) {

        super(msg);
    }
}
