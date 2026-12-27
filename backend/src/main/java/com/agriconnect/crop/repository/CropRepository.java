package com.agriconnect.crop.repository;

import com.agriconnect.crop.entity.Crop;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CropRepository extends JpaRepository<Crop, UUID> {
    List<Crop> findByActiveTrueOrderByNameEnAsc();
}
