package com.agriconnect.auth.dto;

public record SendOtpResponse(
        String maskedPhoneNumber,
        int expiresInSeconds,
        int otpLength,
        String provider
) {
}
