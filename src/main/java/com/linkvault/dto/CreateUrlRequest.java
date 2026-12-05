package com.linkvault.dto;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.linkvault.validation.HttpUrl;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUrlRequest {

    @NotBlank(message = "Original URL is required")
    @Size(max = 2040, message = "Original URL must not exceed 2040 characters")
    @HttpUrl
    private String originalUrl;

    @Future(message = "Expiration time must be in the future")
    @JsonAlias("expireAt")
    private LocalDateTime expiresAt;

    public CreateUrlRequest() {
    }

    public CreateUrlRequest(String originalUrl, LocalDateTime expiresAt) {
        this.originalUrl = originalUrl;
        this.expiresAt = expiresAt;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public void setOriginalUrl(String originalUrl) {
        this.originalUrl = originalUrl;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
