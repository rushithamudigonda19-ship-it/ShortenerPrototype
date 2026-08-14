package com.Url.aiurlshortener.service;

import com.Url.aiurlshortener.dto.CreateShortUrlRequest;
import com.Url.aiurlshortener.dto.ShortUrlResponse;
import com.Url.aiurlshortener.model.ShortUrl;
import com.Url.aiurlshortener.repository.ShortUrlRepository;
import com.Url.aiurlshortener.util.ShortCodeGenerator;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.Optional;


@Service
public class ShortUrlService {

    private final ShortUrlRepository repository;
    private final ShortCodeGenerator generator = new ShortCodeGenerator();

    public ShortUrlService(ShortUrlRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ShortUrlResponse createShortUrl(CreateShortUrlRequest request) {
        validateUrl(request.getLongUrl());

        String shortCode = generateUniqueCode();

        ShortUrl shortUrl = new ShortUrl(shortCode, request.getLongUrl(), LocalDateTime.now());

        if (request.getTtlHours() != null && request.getTtlHours() > 0) {
            shortUrl.setExpiresAt(LocalDateTime.now().plusHours(request.getTtlHours()));
        }

        ShortUrl saved = repository.save(shortUrl);
        return toResponse(saved);
    }

    @Transactional
    public Optional<String> resolveLongUrl(String shortCode) {
        Optional<ShortUrl> opt = repository.findByShortCode(shortCode);
        if (opt.isEmpty()) return Optional.empty();

        ShortUrl url = opt.get();

        if (url.getExpiresAt() != null && url.getExpiresAt().isBefore(LocalDateTime.now())) {
            return Optional.empty();
        }

        url.setClickCount(url.getClickCount() + 1);
        url.setLastAccessedAt(LocalDateTime.now());
        repository.save(url);

        return Optional.of(url.getLongUrl());
    }

    public Optional<ShortUrlResponse> getDetails(String shortCode) {
        return repository.findByShortCode(shortCode).map(this::toResponse);
    }

    private String generateUniqueCode() {
        String code;
        do {
            code = generator.generate();
        } while (repository.existsByShortCode(code));
        return code;
    }

    private void validateUrl(String url) {
        try { new URL(url); }
        catch (Exception e) { throw new IllegalArgumentException("Invalid URL: " + url); }
    }

    private ShortUrlResponse toResponse(ShortUrl url) {
        return new ShortUrlResponse(
                url.getShortCode(),
                url.getLongUrl(),
                url.getCreatedAt(),
                url.getExpiresAt(),
                url.getClickCount(),
                url.getLastAccessedAt()
        );
    }
}
