package com.example.urlshortener.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Custom settings, bound from the "app.*" keys in application.properties.
 */

@ConfigurationProperties(prefix = "app")
public record AppProperties(String baseUrl, int codeLength) {
    public AppProperties {
        if (baseUrl == null || baseUrl.isBlank()) baseUrl = "http://localhost:8080";
        if (baseUrl.endsWith("/")) baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        if (codeLength < 4) codeLength = 7;
    }
}
