package com.example.urlshortener.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record ShortenRequest(
        @NotBlank(message = "url is required")
        @Size(max = 2048, message = "url must be at most 2048 characters")
        String url,

        @Pattern(regexp = "^[A-Za-z0-9_-]{3,32}$",
                message = "customAlias must be 3-32 characters: letters, digits, '_' or '-'")
        String customAlias,

        @Positive(message = "expiresInDays must be positive")
        @Max(value = 3650, message = "expiresInDays must be at most 3650")
        Integer expiresInDays
) {
}
