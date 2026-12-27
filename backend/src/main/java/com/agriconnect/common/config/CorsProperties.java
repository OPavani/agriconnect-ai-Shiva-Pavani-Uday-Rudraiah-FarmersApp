package com.agriconnect.common.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties(prefix = "agriconnect.cors")
public record CorsProperties(
        List<String> allowedOrigins
) {
}
