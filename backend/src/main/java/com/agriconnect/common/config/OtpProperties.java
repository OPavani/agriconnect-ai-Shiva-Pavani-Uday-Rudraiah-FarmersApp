package com.agriconnect.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "agriconnect.otp")
public record OtpProperties(
        int expirySeconds,
        int maxAttempts,
        int rateLimitPerPhonePerHour,
        int length,
        String provider
) {
}
