package com.agriconnect.farm.mapper;

import com.agriconnect.farm.dto.FarmResponse;
import com.agriconnect.farm.entity.Farm;
import com.agriconnect.location.service.LocationService;
import org.springframework.stereotype.Component;

@Component
public class FarmMapper {

    private final LocationService locationService;

    public FarmMapper(LocationService locationService) {
        this.locationService = locationService;
    }

    public FarmResponse toResponse(Farm farm) {
        return new FarmResponse(
                farm.getId(),
                farm.getFarmer().getId(),
                farm.getName(),
                farm.getTotalArea(),
                farm.getAreaUnit(),
                farm.getTotalAreaAcres(),
                farm.getSurveyNumber(),
                farm.getOwnershipType(),
                farm.getNotes(),
                locationService.toResponse(farm.getLocation()),
                farm.getCreatedAt(),
                farm.getUpdatedAt()
        );
    }
}
