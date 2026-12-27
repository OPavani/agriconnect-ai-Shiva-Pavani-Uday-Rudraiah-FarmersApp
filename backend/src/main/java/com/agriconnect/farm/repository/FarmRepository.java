package com.agriconnect.farm.repository;

import com.agriconnect.farm.entity.Farm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FarmRepository extends JpaRepository<Farm, UUID> {
    List<Farm> findByFarmerIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID farmerId);
    Optional<Farm> findByIdAndDeletedAtIsNull(UUID id);
    long countByFarmerIdAndDeletedAtIsNull(UUID farmerId);
}
