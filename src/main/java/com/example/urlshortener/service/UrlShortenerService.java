package com.example.urlshortener.service;

import com.example.urlshortener.config.AppProperties;
import com.example.urlshortener.dto.ShortUrlResponse;
import com.example.urlshortener.dto.ShortenRequest;
import com.example.urlshortener.exception.AliasTakenException;
import com.example.urlshortener.exception.ExpiredException;
import com.example.urlshortener.exception.InvalidUrlException;
import com.example.urlshortener.exception.NotFoundException;
import com.example.urlshortener.model.ShortUrl;
import com.example.urlshortener.repository.ShortUrlRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Set;

@Service
public class UrlShortenerService {

    private static final int MAX_GENERATION_ATTEMPTS = 10;
    //Paths not allowed
    private static final Set<String> RESERVED = Set.of("api", "actuator", "h2-console", "static", "error");

    private final ShortUrlRepository repository;
    private final CodeGenerator generator;
    private final AppProperties props;

    public UrlShortenerService(ShortUrlRepository repository, CodeGenerator generator, AppProperties props) {
        this.repository = repository;
        this.generator = generator;
        this.props = props;
    }

    @Transactional
    public ShortUrlResponse shorten(ShortenRequest request) {
        String url = normalizeAndValidate(request.url());
        Instant expiresAt = request.expiresInDays() == null
                ? null
                : Instant.now().plus(request.expiresInDays(), ChronoUnit.DAYS);

        ShortUrl saved;
        if (request.customAlias() != null && !request.customAlias().isBlank()) {
            String alias = request.customAlias();
            if (RESERVED.contains(alias.toLowerCase(Locale.ROOT)) || repository.existsByShortCode(alias)) {
                throw new AliasTakenException(alias);
            }
            try {
                saved = repository.saveAndFlush(new ShortUrl(alias, url, expiresAt));
            } catch (DataIntegrityViolationException e) { // lost a race with another request
                throw new AliasTakenException(alias);
            }
        } else {
            saved = saveWithGeneratedCode(url, expiresAt);
        }
        return ShortUrlResponse.from(saved, props.baseUrl());
    }

    private ShortUrl saveWithGeneratedCode(String url, Instant expiresAt) {
        for (int i = 0; i < MAX_GENERATION_ATTEMPTS; i++) {
            String code = generator.next();
            if (repository.existsByShortCode(code)) continue;
            try {
                return repository.saveAndFlush(new ShortUrl(code, url, expiresAt));
            } catch (DataIntegrityViolationException ignored) {
                // collision, try again
            }
        }
        throw new IllegalStateException("Could not generate a unique short code");
    }

    // Looks up the target, records the click and returns the original URL.
    @Transactional
    public String resolveAndTrack(String code) {
        ShortUrl entity = repository.findByShortCode(code).orElseThrow(() -> new NotFoundException(code));
        if (entity.isExpired()) throw new ExpiredException(code);
        repository.incrementClicks(entity.getId());
        return entity.getOriginalUrl();
    }

    @Transactional(readOnly = true)
    public ShortUrlResponse stats(String code) {
        ShortUrl entity = repository.findByShortCode(code).orElseThrow(() -> new NotFoundException(code));
        return ShortUrlResponse.from(entity, props.baseUrl());
    }

    @Transactional
    public void delete(String code) {
        if (repository.deleteByCode(code) == 0) throw new NotFoundException(code);
    }

    //Hourly cleanup
    @Scheduled(fixedRate = 3_600_000)
    @Transactional
    public void purgeExpired() {
        repository.deleteExpired(Instant.now());
    }

    private String normalizeAndValidate(String raw) {
        if (raw == null || raw.isBlank()) throw new InvalidUrlException("URL cannot be empty");
        String candidate = raw.trim();
        try {
            URI uri = new URI(candidate);
            String scheme = uri.getScheme();
            if (scheme == null || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
                throw new InvalidUrlException("Only http and https URLs are supported");
            }
            if (uri.getHost() == null || uri.getHost().isBlank()) {
                throw new InvalidUrlException("URL must contain a host");
            }
            return candidate;
        } catch (URISyntaxException e) {
            throw new InvalidUrlException("Malformed URL: " + e.getReason());
        }
    }
}
