package com.Url.aiurlshortener.controller;

import com.Url.aiurlshortener.dto.CreateShortUrlRequest;
import com.Url.aiurlshortener.dto.ShortUrlResponse;
import com.Url.aiurlshortener.service.ShortUrlService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Optional;

@RestController
public class ShortUrlController {

    private final ShortUrlService service;

    public ShortUrlController(ShortUrlService service) {
        this.service = service;
    }

    @PostMapping("/api/urls")
    public ResponseEntity<ShortUrlResponse> create(@Valid @RequestBody CreateShortUrlRequest req) {
        ShortUrlResponse response = service.createShortUrl(req);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{shortCode}")
                .buildAndExpand(response.getShortCode())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @GetMapping("/{shortCode}")
    public ResponseEntity<Void> redirect(@PathVariable String shortCode) {
        Optional<String> longUrl = service.resolveLongUrl(shortCode);

        if (longUrl.isEmpty()) return ResponseEntity.notFound().build();

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create(longUrl.get()));
        return new ResponseEntity<>(headers, HttpStatus.FOUND);
    }

    @GetMapping("/api/urls/{shortCode}")
    public ResponseEntity<ShortUrlResponse> details(@PathVariable String shortCode) {
        return service.getDetails(shortCode)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
