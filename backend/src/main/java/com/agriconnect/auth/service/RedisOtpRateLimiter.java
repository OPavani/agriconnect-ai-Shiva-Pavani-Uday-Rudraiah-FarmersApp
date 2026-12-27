package com.agriconnect.auth.service;

import com.agriconnect.common.exception.TooManyRequestsException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class RedisOtpRateLimiter implements OtpRateLimiter {

    private static final Logger log = LoggerFactory.getLogger(RedisOtpRateLimiter.class);
    private static final String KEY_PREFIX = "agriconnect:otp:rl:";

    private final StringRedisTemplate redisTemplate;

    public RedisOtpRateLimiter(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public void checkAndIncrement(String phoneNumber, int maxPerHour) {
        String key = KEY_PREFIX + phoneNumber;
        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1L) {
            redisTemplate.expire(key, Duration.ofHours(1));
        }
        if (count != null && count > maxPerHour) {
            log.warn("OTP rate limit exceeded for key suffix={}", phoneNumber.substring(Math.max(0, phoneNumber.length() - 4)));
            throw new TooManyRequestsException("auth.otp.rate_limited", "Too many OTP requests. Please try again later");
        }
    }
}
