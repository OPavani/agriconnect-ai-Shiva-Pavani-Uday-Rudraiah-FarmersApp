package com.agriconnect.farmer.mapper;

import com.agriconnect.farmer.dto.FarmerProfileResponse;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.location.service.LocationService;
import org.springframework.stereotype.Component;

@Component
public class FarmerMapper {

    private final LocationService locationService;

    public FarmerMapper(LocationService locationService) {
        this.locationService = locationService;
    }

    public FarmerProfileResponse toResponse(FarmerProfile profile) {
        return new FarmerProfileResponse(
                profile.getId(),
                profile.getUser().getId(),
                profile.getFarmerCode(),
                profile.getFullName(),
                profile.getUser().getPhoneNumber(),
                profile.getPreferredLanguage(),
                profile.getExperienceYears(),
                locationService.toResponse(profile.getLocation()),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
