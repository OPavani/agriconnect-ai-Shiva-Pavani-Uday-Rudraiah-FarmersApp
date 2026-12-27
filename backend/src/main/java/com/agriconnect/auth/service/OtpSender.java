package com.agriconnect.auth.service;

public interface OtpSender {
    String providerName();
    void sendOtp(String phoneNumber, String otpCode, int expirySeconds);
}
