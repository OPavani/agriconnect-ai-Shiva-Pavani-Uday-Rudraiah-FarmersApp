package com.agriconnect.auth.service;

import com.agriconnect.auth.dto.*;
import com.agriconnect.auth.entity.*;
import com.agriconnect.auth.repository.OtpChallengeRepository;
import com.agriconnect.auth.repository.UserRepository;
import com.agriconnect.auth.repository.UserRoleRepository;
import com.agriconnect.auth.repository.UserSessionRepository;
import com.agriconnect.common.audit.AuditService;
import com.agriconnect.common.config.OtpProperties;
import com.agriconnect.common.exception.BadRequestException;
import com.agriconnect.common.exception.TooManyRequestsException;
import com.agriconnect.common.exception.UnauthorizedException;
import com.agriconnect.common.security.JwtTokenProvider;
import com.agriconnect.common.util.HashUtil;
import com.agriconnect.common.util.PhoneNumberUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final UserSessionRepository userSessionRepository;
    private final OtpChallengeRepository otpChallengeRepository;
    private final OtpSender otpSender;
    private final OtpRateLimiter otpRateLimiter;
    private final OtpProperties otpProperties;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserService userService;
    private final AuditService auditService;

    public AuthService(UserRepository userRepository,
                       UserRoleRepository userRoleRepository,
                       UserSessionRepository userSessionRepository,
                       OtpChallengeRepository otpChallengeRepository,
                       OtpSender otpSender,
                       OtpRateLimiter otpRateLimiter,
                       OtpProperties otpProperties,
                       JwtTokenProvider jwtTokenProvider,
                       UserService userService,
                       AuditService auditService) {
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.userSessionRepository = userSessionRepository;
        this.otpChallengeRepository = otpChallengeRepository;
        this.otpSender = otpSender;
        this.otpRateLimiter = otpRateLimiter;
        this.otpProperties = otpProperties;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userService = userService;
        this.auditService = auditService;
    }

    @Transactional
    public SendOtpResponse sendOtp(SendOtpRequest request) {
        String normalizedPhone = PhoneNumberUtil.normalizeIndianMobile(request.phoneNumber());
        otpRateLimiter.checkAndIncrement(normalizedPhone, otpProperties.rateLimitPerPhonePerHour());

        String otpCode = generateNumericOtp(otpProperties.length());

        OtpChallenge challenge = new OtpChallenge();
        challenge.setPhoneNumber(normalizedPhone);
        challenge.setOtpHash(HashUtil.sha256(normalizedPhone + ":" + otpCode));
        challenge.setPurpose("LOGIN");
        challenge.setAttempts(0);
        challenge.setMaxAttempts(otpProperties.maxAttempts());
        challenge.setExpiresAt(Instant.now().plusSeconds(otpProperties.expirySeconds()));
        otpChallengeRepository.save(challenge);

        otpSender.sendOtp(normalizedPhone, otpCode, otpProperties.expirySeconds());

        return new SendOtpResponse(
                PhoneNumberUtil.mask(normalizedPhone),
                otpProperties.expirySeconds(),
                otpProperties.length(),
                otpSender.providerName()
        );
    }

    @Transactional
    public AuthResponse verifyOtp(VerifyOtpRequest request) {
        String normalizedPhone = PhoneNumberUtil.normalizeIndianMobile(request.phoneNumber());
        OtpChallenge challenge = otpChallengeRepository
                .findTopByPhoneNumberAndVerifiedAtIsNullOrderByCreatedAtDesc(normalizedPhone)
                .orElseThrow(() -> new BadRequestException("auth.otp.invalid", "No active OTP request found"));

        Instant now = Instant.now();
        if (challenge.getExpiresAt().isBefore(now)) {
            throw new BadRequestException("auth.otp.expired", "OTP has expired. Please request a new one");
        }
        if (challenge.getAttempts() >= challenge.getMaxAttempts()) {
            throw new TooManyRequestsException("auth.otp.max_attempts", "Maximum OTP attempts exceeded");
        }

        String candidateHash = HashUtil.sha256(normalizedPhone + ":" + request.otp().trim());
        if (!candidateHash.equals(challenge.getOtpHash())) {
            challenge.setAttempts(challenge.getAttempts() + 1);
            otpChallengeRepository.save(challenge);
            throw new BadRequestException("auth.otp.invalid", "Invalid OTP code");
        }

        challenge.setVerifiedAt(now);
        otpChallengeRepository.save(challenge);

        boolean[] isNewUser = {false};
        User user = userRepository.findByPhoneNumberAndDeletedAtIsNull(normalizedPhone)
                .orElseGet(() -> {
                    isNewUser[0] = true;
                    User created = new User();
                    created.setPhoneNumber(normalizedPhone);
                    created.setPreferredLanguage("te");
                    created.setStatus(UserStatus.ACTIVE);
                    created.setPhoneVerified(true);
                    created.setActive(true);
                    User saved = userRepository.save(created);
                    userRoleRepository.save(new UserRole(saved, RoleType.ROLE_FARMER));
                    return saved;
                });

        user.setPhoneVerified(true);
        user.setLastLoginAt(now);
        user = userRepository.save(user);

        Set<String> roles = userRoleRepository.findByUserId(user.getId()).stream()
                .map(UserRole::getRoleName)
                .map(Enum::name)
                .collect(Collectors.toSet());

        String refreshToken = createRefreshSession(user, request.deviceInfo());
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getPhoneNumber(), roles);

        auditService.record(user.getId(), roles.stream().findFirst().orElse("ROLE_FARMER"),
                isNewUser[0] ? "USER_REGISTERED" : "USER_LOGGED_IN", "users", user.getId(),
                Map.of("phone", PhoneNumberUtil.mask(normalizedPhone)));

        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtTokenProvider.accessTokenExpirySeconds(),
                refreshToken,
                isNewUser[0],
                userService.toResponse(user)
        );
    }

    @Transactional
    public AuthResponse refresh(RefreshTokenRequest request) {
        String tokenHash = HashUtil.sha256(request.refreshToken().trim());
        UserSession session = userSessionRepository.findByRefreshTokenHash(tokenHash)
                .orElseThrow(() -> new UnauthorizedException("auth.token.invalid", "Invalid refresh token"));

        Instant now = Instant.now();
        if (!session.isValidAt(now)) {
            throw new UnauthorizedException("auth.token.invalid", "Refresh token expired or revoked");
        }

        // Rotate refresh token
        session.setRevokedAt(now);
        userSessionRepository.save(session);

        User user = session.getUser();
        Set<String> roles = userRoleRepository.findByUserId(user.getId()).stream()
                .map(UserRole::getRoleName)
                .map(Enum::name)
                .collect(Collectors.toSet());

        String newRefreshToken = createRefreshSession(user, session.getDeviceInfo());
        String accessToken = jwtTokenProvider.generateAccessToken(user.getId(), user.getPhoneNumber(), roles);

        return new AuthResponse(
                "Bearer",
                accessToken,
                jwtTokenProvider.accessTokenExpirySeconds(),
                newRefreshToken,
                false,
                userService.toResponse(user)
        );
    }

    @Transactional
    public void logout(LogoutRequest request) {
        if (request == null || request.refreshToken() == null || request.refreshToken().isBlank()) {
            return;
        }
        String tokenHash = HashUtil.sha256(request.refreshToken().trim());
        userSessionRepository.findByRefreshTokenHash(tokenHash).ifPresent(session -> {
            if (session.getRevokedAt() == null) {
                session.setRevokedAt(Instant.now());
                userSessionRepository.save(session);
            }
        });
    }

    private String createRefreshSession(User user, String deviceInfo) {
        byte[] bytes = new byte[48];
        SECURE_RANDOM.nextBytes(bytes);
        String rawRefreshToken = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        UserSession session = new UserSession();
        session.setUser(user);
        session.setRefreshTokenHash(HashUtil.sha256(rawRefreshToken));
        session.setDeviceInfo(deviceInfo);
        session.setExpiresAt(jwtTokenProvider.refreshTokenExpiry());
        userSessionRepository.save(session);
        return rawRefreshToken;
    }

    private String generateNumericOtp(int length) {
        int bound = (int) Math.pow(10, length);
        int code = SECURE_RANDOM.nextInt(bound);
        return String.format("%0" + length + "d", code);
    }
}
