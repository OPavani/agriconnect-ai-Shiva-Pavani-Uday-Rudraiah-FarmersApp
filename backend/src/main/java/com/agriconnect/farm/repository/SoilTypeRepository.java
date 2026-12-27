package com.agriconnect.farm.repository;

import com.agriconnect.farm.entity.SoilType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SoilTypeRepository extends JpaRepository<SoilType, UUID> {
    List<SoilType> findByActiveTrueOrderByNameEnAsc();
}
