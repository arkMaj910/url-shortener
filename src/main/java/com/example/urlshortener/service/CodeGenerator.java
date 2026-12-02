package com.example.urlshortener.service;

import com.example.urlshortener.config.AppProperties;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/** Generates random base62 codes (62^7 is about 3.5 trillion combinations). */
@Component
public class CodeGenerator {

    private static final char[] ALPHABET =
            "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();

    private final SecureRandom random = new SecureRandom();
    private final int length;

    public CodeGenerator(AppProperties props) {
        this.length = props.codeLength();
    }

    public String next() {
        char[] out = new char[length];
        for (int i = 0; i < length; i++) {
            out[i] = ALPHABET[random.nextInt(ALPHABET.length)];
        }
        return new String(out);
    }
}
