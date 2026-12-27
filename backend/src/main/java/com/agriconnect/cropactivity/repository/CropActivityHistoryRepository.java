package com.agriconnect.cropactivity.repository;

import com.agriconnect.cropactivity.entity.CropActivityHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CropActivityHistoryRepository extends JpaRepository<CropActivityHistory, UUID> {
    List<CropActivityHistory> findByFieldCropFieldCropIdOrderByActivityDateDescCreatedAtDesc(UUID fieldCropId);
}
