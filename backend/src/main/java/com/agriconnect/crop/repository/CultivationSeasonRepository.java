package com.agriconnect.crop.repository;

import com.agriconnect.crop.entity.CultivationSeason;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CultivationSeasonRepository extends JpaRepository<CultivationSeason, UUID> {
    List<CultivationSeason> findByActiveTrueOrderByNameEnAsc();
}
