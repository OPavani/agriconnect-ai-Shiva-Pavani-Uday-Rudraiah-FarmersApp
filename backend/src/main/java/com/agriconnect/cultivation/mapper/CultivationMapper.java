package com.agriconnect.cultivation.mapper;

import com.agriconnect.cultivation.dto.CultivationResponse;
import com.agriconnect.cultivation.entity.FieldCrop;
import org.springframework.stereotype.Component;

@Component
public class CultivationMapper {

    public CultivationResponse toResponse(FieldCrop fc) {
        return new CultivationResponse(
                fc.getFieldCropId(),
                fc.getField().getId(),
                fc.getField().getName(),
                fc.getField().getFarm().getId(),
                fc.getField().getFarm().getName(),
                fc.getCrop().getId(),
                fc.getCrop().getNameEn(),
                fc.getCrop().getNameTe(),
                fc.getVariety() != null ? fc.getVariety().getId() : null,
                fc.getVariety() != null ? fc.getVariety().getNameEn() : null,
                fc.getVariety() != null ? fc.getVariety().getNameTe() : null,
                fc.getSeason() != null ? fc.getSeason().getId() : null,
                fc.getSeason() != null ? fc.getSeason().getNameEn() : null,
                fc.getSeason() != null ? fc.getSeason().getNameTe() : null,
                fc.getSeasonYear(),
                fc.getCurrentStage() != null ? fc.getCurrentStage().getId() : null,
                fc.getCurrentStage() != null ? fc.getCurrentStage().getNameEn() : null,
                fc.getCurrentStage() != null ? fc.getCurrentStage().getNameTe() : null,
                fc.getCultivatedArea(),
                fc.getAreaUnit(),
                fc.getCultivatedAreaAcres(),
                fc.getSowingDate(),
                fc.getExpectedHarvestDate(),
                fc.getActualHarvestDate(),
                fc.getStatus(),
                fc.getNotes(),
                fc.getCreatedAt(),
                fc.getUpdatedAt()
        );
    }
}
