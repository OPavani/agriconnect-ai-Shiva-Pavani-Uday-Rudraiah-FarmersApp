package com.agriconnect.farm.repository;

import com.agriconnect.farm.entity.IrrigationType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface IrrigationTypeRepository extends JpaRepository<IrrigationType, UUID> {
    List<IrrigationType> findByActiveTrueOrderByNameEnAsc();
}
