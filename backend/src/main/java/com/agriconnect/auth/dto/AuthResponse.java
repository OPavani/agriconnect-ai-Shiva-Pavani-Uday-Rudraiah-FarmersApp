package com.agriconnect.auth.dto;

public record AuthResponse(
        String tokenType,
        String accessToken,
        long expiresInSeconds,
        String refreshToken,
        boolean newUser,
        UserResponse user
) {
}
