package com.spandev.dating.exception.minio;

public class DirectoryDoesNotExistException extends RuntimeException {

    public DirectoryDoesNotExistException() {

        super();
    }

    public DirectoryDoesNotExistException(String msg) {

        super(msg);
    }
}
