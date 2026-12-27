package com.agriconnect.auth.service;

public interface OtpRateLimiter {
    void checkAndIncrement(String phoneNumber, int maxPerHour);
}
