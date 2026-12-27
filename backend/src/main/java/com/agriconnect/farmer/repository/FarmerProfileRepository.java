package com.agriconnect.farmer.repository;

import com.agriconnect.farmer.entity.FarmerProfile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface FarmerProfileRepository extends JpaRepository<FarmerProfile, UUID> {
    Optional<FarmerProfile> findByUserIdAndDeletedAtIsNull(UUID userId);
    boolean existsByUserIdAndDeletedAtIsNull(UUID userId);
}
