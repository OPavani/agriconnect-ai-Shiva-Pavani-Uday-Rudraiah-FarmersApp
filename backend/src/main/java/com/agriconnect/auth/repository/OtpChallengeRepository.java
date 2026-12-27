package com.agriconnect.auth.repository;

import com.agriconnect.auth.entity.OtpChallenge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OtpChallengeRepository extends JpaRepository<OtpChallenge, UUID> {
    Optional<OtpChallenge> findTopByPhoneNumberAndVerifiedAtIsNullOrderByCreatedAtDesc(String phoneNumber);
}
