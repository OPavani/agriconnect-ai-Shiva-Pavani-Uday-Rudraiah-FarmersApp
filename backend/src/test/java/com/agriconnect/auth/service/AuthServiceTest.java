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
import com.agriconnect.common.security.JwtTokenProvider;
import com.agriconnect.common.util.HashUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private UserRoleRepository userRoleRepository;
    @Mock private UserSessionRepository userSessionRepository;
    @Mock private OtpChallengeRepository otpChallengeRepository;
    @Mock private OtpSender otpSender;
    @Mock private OtpRateLimiter otpRateLimiter;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private UserService userService;
    @Mock private AuditService auditService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        OtpProperties props = new OtpProperties(300, 5, 5, 6, "logging");
        authService = new AuthService(userRepository, userRoleRepository, userSessionRepository,
                otpChallengeRepository, otpSender, otpRateLimiter, props, jwtTokenProvider,
                userService, auditService);
    }

    @Test
    void sendOtpStoresHashedChallengeAndInvokesSender() {
        when(otpSender.providerName()).thenReturn("logging");
        when(otpChallengeRepository.save(any(OtpChallenge.class))).thenAnswer(i -> i.getArgument(0));

        SendOtpResponse response = authService.sendOtp(new SendOtpRequest("9876543210"));

        verify(otpRateLimiter).checkAndIncrement("+919876543210", 5);
        verify(otpSender).sendOtp(eq("+919876543210"), anyString(), eq(300));
        assertEquals(300, response.expiresInSeconds());
        assertEquals(6, response.otpLength());
    }

    @Test
    void verifyOtpCreatesNewFarmerUserAndReturnsTokens() {
        String phone = "+919876543210";
        String otp = "123456";
        OtpChallenge challenge = new OtpChallenge();
        challenge.setPhoneNumber(phone);
        challenge.setOtpHash(HashUtil.sha256(phone + ":" + otp));
        challenge.setMaxAttempts(5);
        challenge.setExpiresAt(Instant.now().plusSeconds(120));

        User created = new User();
        created.setId(UUID.randomUUID());
        created.setPhoneNumber(phone);

        when(otpChallengeRepository.findTopByPhoneNumberAndVerifiedAtIsNullOrderByCreatedAtDesc(phone))
                .thenReturn(Optional.of(challenge));
        when(userRepository.findByPhoneNumberAndDeletedAtIsNull(phone)).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(created);
        when(userRoleRepository.findByUserId(created.getId()))
                .thenReturn(List.of(new UserRole(created, RoleType.ROLE_FARMER)));
        when(jwtTokenProvider.generateAccessToken(eq(created.getId()), eq(phone), eq(Set.of("ROLE_FARMER"))))
                .thenReturn("jwt-access-token");
        when(jwtTokenProvider.accessTokenExpirySeconds()).thenReturn(1800L);
        when(jwtTokenProvider.refreshTokenExpiry()).thenReturn(Instant.now().plusSeconds(86400));
        when(userService.toResponse(created)).thenReturn(new UserResponse(
                created.getId(), phone, null, null, "te", true, Set.of("ROLE_FARMER"), false, Instant.now()));

        AuthResponse response = authService.verifyOtp(new VerifyOtpRequest("9876543210", otp, "android"));

        assertTrue(response.newUser());
        assertEquals("jwt-access-token", response.accessToken());
        assertNotNull(response.refreshToken());
        verify(userSessionRepository).save(any(UserSession.class));
        verify(userRoleRepository).save(any(UserRole.class));
    }

    @Test
    void verifyOtpRejectsWrongCodeAndIncrementsAttempts() {
        String phone = "+919876543210";
        OtpChallenge challenge = new OtpChallenge();
        challenge.setPhoneNumber(phone);
        challenge.setOtpHash(HashUtil.sha256(phone + ":111111"));
        challenge.setMaxAttempts(5);
        challenge.setAttempts(0);
        challenge.setExpiresAt(Instant.now().plusSeconds(120));

        when(otpChallengeRepository.findTopByPhoneNumberAndVerifiedAtIsNullOrderByCreatedAtDesc(phone))
                .thenReturn(Optional.of(challenge));

        assertThrows(BadRequestException.class,
                () -> authService.verifyOtp(new VerifyOtpRequest("9876543210", "999999", "android")));

        ArgumentCaptor<OtpChallenge> captor = ArgumentCaptor.forClass(OtpChallenge.class);
        verify(otpChallengeRepository).save(captor.capture());
        assertEquals(1, captor.getValue().getAttempts());
    }

    @Test
    void verifyOtpRejectsExpiredChallenge() {
        String phone = "+919876543210";
        OtpChallenge challenge = new OtpChallenge();
        challenge.setPhoneNumber(phone);
        challenge.setOtpHash(HashUtil.sha256(phone + ":123456"));
        challenge.setExpiresAt(Instant.now().minusSeconds(10));

        when(otpChallengeRepository.findTopByPhoneNumberAndVerifiedAtIsNullOrderByCreatedAtDesc(phone))
                .thenReturn(Optional.of(challenge));

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> authService.verifyOtp(new VerifyOtpRequest("9876543210", "123456", "android")));
        assertEquals("auth.otp.expired", ex.getCode());
    }
}
