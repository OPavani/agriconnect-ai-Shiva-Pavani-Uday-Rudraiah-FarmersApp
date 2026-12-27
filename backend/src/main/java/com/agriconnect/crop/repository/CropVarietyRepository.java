package com.agriconnect.crop.repository;

import com.agriconnect.crop.entity.CropVariety;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CropVarietyRepository extends JpaRepository<CropVariety, UUID> {
    List<CropVariety> findByCropIdAndActiveTrueOrderByNameEnAsc(UUID cropId);
}
