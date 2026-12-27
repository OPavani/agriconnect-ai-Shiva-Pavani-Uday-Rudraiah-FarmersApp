package com.agriconnect.cultivation.repository;

import com.agriconnect.cultivation.entity.CultivationStatus;
import com.agriconnect.cultivation.entity.FieldCrop;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FieldCropRepository extends JpaRepository<FieldCrop, UUID> {

    List<FieldCrop> findByFieldIdAndDeletedAtIsNullOrderBySowingDateDesc(UUID fieldId);

    Optional<FieldCrop> findByFieldCropIdAndDeletedAtIsNull(UUID fieldCropId);

    @Query("""
            SELECT COALESCE(SUM(fc.cultivatedAreaAcres), 0)
            FROM FieldCrop fc
            WHERE fc.field.id = :fieldId
              AND fc.deletedAt IS NULL
              AND fc.status IN :occupyingStatuses
              AND (:excludeId IS NULL OR fc.fieldCropId <> :excludeId)
            """)
    BigDecimal sumAllocatedAcres(
            @Param("fieldId") UUID fieldId,
            @Param("occupyingStatuses") Collection<CultivationStatus> occupyingStatuses,
            @Param("excludeId") UUID excludeId
    );

    @Query("""
            SELECT fc FROM FieldCrop fc
            WHERE fc.field.farm.farmer.id = :farmerId
              AND fc.deletedAt IS NULL
              AND fc.status IN :statuses
            ORDER BY fc.sowingDate DESC
            """)
    List<FieldCrop> findByFarmerIdAndStatuses(
            @Param("farmerId") UUID farmerId,
            @Param("statuses") Collection<CultivationStatus> statuses
    );
}
