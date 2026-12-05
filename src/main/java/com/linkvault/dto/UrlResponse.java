package com.linkvault.dto;

import java.time.LocalDateTime;

import com.linkvault.enums.UrlStatus;

public class UrlResponse {

    private final Long id;
    private final String originalUrl;
    private final String shortCode;
    private final String shortUrl;
    private final Boolean active;
    private final UrlStatus status;
    private final Long clickCount;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;
    private final LocalDateTime expiresAt;
    private final LocalDateTime lastAccessedAt;

    public UrlResponse(
            Long id,
            String originalUrl,
            String shortCode,
            String shortUrl,
            Boolean active,
            UrlStatus status,
            Long clickCount,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime expiresAt,
            LocalDateTime lastAccessedAt
    ) {
        this.id = id;
        this.originalUrl = originalUrl;
        this.shortCode = shortCode;
        this.shortUrl = shortUrl;
        this.active = active;
        this.status = status;
        this.clickCount = clickCount;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.expiresAt = expiresAt;
        this.lastAccessedAt = lastAccessedAt;
    }

    public Long getId() {
        return id;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getShortUrl() {
        return shortUrl;
    }

    public Boolean getActive() {
        return active;
    }

    public UrlStatus getStatus() {
        return status;
    }

    public Long getClickCount() {
        return clickCount;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public LocalDateTime getLastAccessedAt() {
        return lastAccessedAt;
    }
}
