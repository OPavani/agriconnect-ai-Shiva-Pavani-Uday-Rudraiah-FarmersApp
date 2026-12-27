package com.agriconnect.fertilizerhistory.repository;

import com.agriconnect.fertilizerhistory.entity.TreatmentHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TreatmentHistoryRepository extends JpaRepository<TreatmentHistory, UUID> {
    List<TreatmentHistory> findByFieldCropFieldCropIdOrderByTreatmentDateDescCreatedAtDesc(UUID fieldCropId);
}
