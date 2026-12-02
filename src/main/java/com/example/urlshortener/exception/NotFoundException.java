package com.example.urlshortener.exception;

public class NotFoundException extends RuntimeException {
    public NotFoundException(String code) {
        super("Short URL not found: " + code);
    }
}
