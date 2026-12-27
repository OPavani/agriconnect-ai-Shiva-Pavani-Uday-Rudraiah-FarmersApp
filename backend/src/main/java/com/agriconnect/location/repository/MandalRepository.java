package com.agriconnect.location.repository;

import com.agriconnect.location.entity.Mandal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MandalRepository extends JpaRepository<Mandal, UUID> {
    List<Mandal> findByDistrictIdAndActiveTrueOrderByNameEnAsc(UUID districtId);
}
