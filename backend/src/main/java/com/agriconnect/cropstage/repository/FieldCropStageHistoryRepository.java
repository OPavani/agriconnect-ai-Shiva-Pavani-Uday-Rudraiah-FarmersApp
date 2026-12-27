package com.agriconnect.cropstage.repository;

import com.agriconnect.cropstage.entity.FieldCropStageHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FieldCropStageHistoryRepository extends JpaRepository<FieldCropStageHistory, UUID> {
    List<FieldCropStageHistory> findByFieldCropFieldCropIdOrderByObservedDateDescCreatedAtDesc(UUID fieldCropId);
}
