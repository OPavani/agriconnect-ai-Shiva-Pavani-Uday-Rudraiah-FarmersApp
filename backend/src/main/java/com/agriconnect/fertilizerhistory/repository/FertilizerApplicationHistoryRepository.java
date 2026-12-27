package com.agriconnect.fertilizerhistory.repository;

import com.agriconnect.fertilizerhistory.entity.FertilizerApplicationHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface FertilizerApplicationHistoryRepository extends JpaRepository<FertilizerApplicationHistory, UUID> {
    List<FertilizerApplicationHistory> findByFieldCropFieldCropIdOrderByApplicationDateDescCreatedAtDesc(UUID fieldCropId);
}
