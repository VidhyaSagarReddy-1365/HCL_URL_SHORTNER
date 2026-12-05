package com.linkvault.dto;

import java.time.LocalDateTime;

public class UserResponse {

    private final Long id;
    private final String username;
    private final LocalDateTime createdAt;

    public UserResponse(Long id, String username, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
