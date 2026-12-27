package com.agriconnect.cropstage.repository;

import com.agriconnect.cropstage.entity.CropStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CropStageRepository extends JpaRepository<CropStage, UUID> {
    List<CropStage> findByCropIdAndActiveTrueOrderBySequenceOrderAsc(UUID cropId);
}
