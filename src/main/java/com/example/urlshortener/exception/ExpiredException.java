package com.example.urlshortener.exception;

public class ExpiredException extends RuntimeException {
    public ExpiredException(String code) {
        super("Short URL has expired: " + code);
    }
}
