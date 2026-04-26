package com.collaborative_task_tracking_system.dto.auth;

public record AuthResponse(
        String token,
        String tokenType,
        long expiresInSeconds
) {
}

