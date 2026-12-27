package com.agriconnect.location.controller;

import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.location.dto.DistrictResponse;
import com.agriconnect.location.dto.MandalResponse;
import com.agriconnect.location.dto.VillageResponse;
import com.agriconnect.location.service.LocationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/locations")
@Tag(name = "Locations", description = "Andhra Pradesh districts, mandals, and villages master data")
public class LocationController {

    private final LocationService locationService;

    public LocationController(LocationService locationService) {
        this.locationService = locationService;
    }

    @GetMapping("/districts")
    @Operation(summary = "List districts (Telugu and English names)")
    public ApiResponse<List<DistrictResponse>> districts() {
        return ApiResponse.ok(locationService.listDistricts());
    }

    @GetMapping("/mandals")
    @Operation(summary = "List mandals by districtId")
    public ApiResponse<List<MandalResponse>> mandals(@RequestParam UUID districtId) {
        return ApiResponse.ok(locationService.listMandals(districtId));
    }

    @GetMapping("/villages")
    @Operation(summary = "List villages by mandalId")
    public ApiResponse<List<VillageResponse>> villages(@RequestParam UUID mandalId) {
        return ApiResponse.ok(locationService.listVillages(mandalId));
    }
}
