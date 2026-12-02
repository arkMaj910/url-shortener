package com.example.urlshortener.dto;

import com.example.urlshortener.model.ShortUrl;

import java.time.Instant;

public record ShortUrlResponse(
        String shortCode,
        String shortUrl,
        String originalUrl,
        Instant createdAt,
        Instant expiresAt,
        long clickCount
) {
    public static ShortUrlResponse from(ShortUrl e, String baseUrl) {
        return new ShortUrlResponse(
                e.getShortCode(),
                baseUrl + "/" + e.getShortCode(),
                e.getOriginalUrl(),
                e.getCreatedAt(),
                e.getExpiresAt(),
                e.getClickCount());
    }
}
