package com.spandev.dating.exception.minio;

public class BucketCreateException extends RuntimeException {

    public BucketCreateException(String msg) {

        super(msg);
    }
}
