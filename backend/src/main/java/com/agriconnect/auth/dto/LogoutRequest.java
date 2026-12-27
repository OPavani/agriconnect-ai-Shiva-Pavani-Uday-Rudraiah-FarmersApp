package com.agriconnect.auth.dto;

public record LogoutRequest(
        String refreshToken
) {
}
