package com.example.urlshortener.exception;

public class AliasTakenException extends RuntimeException {
    public AliasTakenException(String alias) {
        super("Alias is already in use: " + alias);
    }
}
