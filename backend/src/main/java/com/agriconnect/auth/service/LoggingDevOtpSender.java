package com.agriconnect.auth.service;

import com.agriconnect.common.util.PhoneNumberUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Development-only OTP sender that logs generated OTPs.
 * Configure a real SMS gateway implementation (e.g. MSG91 / AWS SNS / Azure Communication Services)
 * for staging and production deployments.
 */
@Component
@ConditionalOnProperty(name = "agriconnect.otp.provider", havingValue = "logging", matchIfMissing = true)
public class LoggingDevOtpSender implements OtpSender {

    private static final Logger log = LoggerFactory.getLogger(LoggingDevOtpSender.class);

    @Override
    public String providerName() {
        return "logging";
    }

    @Override
    public void sendOtp(String phoneNumber, String otpCode, int expirySeconds) {
        log.warn("[DEV-ONLY OTP] phone={} otp={} expiresIn={}s (Replace with real SMS gateway in production)",
                PhoneNumberUtil.mask(phoneNumber), otpCode, expirySeconds);
    }
}
