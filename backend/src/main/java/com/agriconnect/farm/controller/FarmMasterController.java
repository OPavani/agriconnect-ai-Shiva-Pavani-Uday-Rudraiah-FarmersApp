package com.agriconnect.farm.controller;

import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.farm.dto.IrrigationTypeResponse;
import com.agriconnect.farm.dto.SoilTypeResponse;
import com.agriconnect.farm.service.FarmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/master")
@Tag(name = "Master Data", description = "Soil, irrigation, season, and crop master data")
public class FarmMasterController {

    private final FarmService farmService;

    public FarmMasterController(FarmService farmService) {
        this.farmService = farmService;
    }

    @GetMapping("/soil-types")
    @Operation(summary = "List soil types (Telugu and English)")
    public ApiResponse<List<SoilTypeResponse>> soilTypes() {
        return ApiResponse.ok(farmService.listSoilTypes());
    }

    @GetMapping("/irrigation-types")
    @Operation(summary = "List irrigation types (Telugu and English)")
    public ApiResponse<List<IrrigationTypeResponse>> irrigationTypes() {
        return ApiResponse.ok(farmService.listIrrigationTypes());
    }
}
