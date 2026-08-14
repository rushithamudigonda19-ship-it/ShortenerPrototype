package com.Url.aiurlshortener.dto;

import java.time.LocalDateTime;

public class ShortUrlResponse {

    private String shortCode;
    private String longUrl;
    private LocalDateTime createdAt;
    private LocalDateTime expiresAt;
    private long clickCount;
    private LocalDateTime lastAccessedAt;

    public ShortUrlResponse(String shortCode, String longUrl, LocalDateTime createdAt,
                            LocalDateTime expiresAt, long clickCount, LocalDateTime lastAccessedAt) {
        this.shortCode = shortCode;
        this.longUrl = longUrl;
        this.createdAt = createdAt;
        this.expiresAt = expiresAt;
        this.clickCount = clickCount;
        this.lastAccessedAt = lastAccessedAt;
    }

    public String getShortCode() { return shortCode; }
    public String getLongUrl() { return longUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public long getClickCount() { return clickCount; }
    public LocalDateTime getLastAccessedAt() { return lastAccessedAt; }
}
