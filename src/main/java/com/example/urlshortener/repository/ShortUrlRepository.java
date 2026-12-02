package com.example.urlshortener.repository;

import com.example.urlshortener.model.ShortUrl;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface ShortUrlRepository extends JpaRepository<ShortUrl, Long> {

    Optional<ShortUrl> findByShortCode(String shortCode);

    boolean existsByShortCode(String shortCode);

    /** Atomic increment, safe under concurrent clicks. */
    @Modifying(clearAutomatically = true)
    @Query("update ShortUrl s set s.clickCount = s.clickCount + 1 where s.id = :id")
    void incrementClicks(@Param("id") Long id);

    @Modifying
    @Query("delete from ShortUrl s where s.shortCode = :code")
    int deleteByCode(@Param("code") String code);

    @Modifying
    @Query("delete from ShortUrl s where s.expiresAt is not null and s.expiresAt < :now")
    int deleteExpired(@Param("now") Instant now);
}
