package com.agriconnect.field.repository;

import com.agriconnect.field.entity.Field;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FieldRepository extends JpaRepository<Field, UUID> {
    List<Field> findByFarmIdAndDeletedAtIsNullOrderByCreatedAtDesc(UUID farmId);
    Optional<Field> findByIdAndDeletedAtIsNull(UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT f FROM Field f WHERE f.id = :id AND f.deletedAt IS NULL")
    Optional<Field> findByIdForUpdate(@Param("id") UUID id);

    @Query("SELECT COUNT(f) FROM Field f WHERE f.farm.farmer.id = :farmerId AND f.deletedAt IS NULL")
    long countByFarmerId(@Param("farmerId") UUID farmerId);
}
