package com.agriconnect.field.mapper;

import com.agriconnect.field.dto.FieldResponse;
import com.agriconnect.field.entity.Field;
import org.springframework.stereotype.Component;

@Component
public class FieldMapper {

    public FieldResponse toResponse(Field field) {
        return new FieldResponse(
                field.getId(),
                field.getFarm().getId(),
                field.getFarm().getName(),
                field.getName(),
                field.getTotalArea(),
                field.getUsableArea(),
                field.getAreaUnit(),
                field.getTotalAreaAcres(),
                field.getUsableAreaAcres(),
                field.getSoilType() != null ? field.getSoilType().getId() : null,
                field.getSoilType() != null ? field.getSoilType().getNameEn() : null,
                field.getSoilType() != null ? field.getSoilType().getNameTe() : null,
                field.getIrrigationType() != null ? field.getIrrigationType().getId() : null,
                field.getIrrigationType() != null ? field.getIrrigationType().getNameEn() : null,
                field.getIrrigationType() != null ? field.getIrrigationType().getNameTe() : null,
                field.getSurveySubdivision(),
                field.getNotes(),
                field.getCreatedAt(),
                field.getUpdatedAt()
        );
    }
}
