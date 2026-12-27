package com.agriconnect.crop.controller;

import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.crop.dto.CropResponse;
import com.agriconnect.crop.dto.CropVarietyResponse;
import com.agriconnect.crop.dto.SeasonResponse;
import com.agriconnect.crop.service.CropMasterService;
import com.agriconnect.cropstage.dto.CropStageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/master")
@Tag(name = "Crop Master Data", description = "Crops, varieties, stages, and cultivation seasons")
public class CropMasterController {

    private final CropMasterService cropMasterService;

    public CropMasterController(CropMasterService cropMasterService) {
        this.cropMasterService = cropMasterService;
    }

    @GetMapping("/crops")
    @Operation(summary = "List active crops (Telugu and English)")
    public ApiResponse<List<CropResponse>> crops() {
        return ApiResponse.ok(cropMasterService.listCrops());
    }

    @GetMapping("/crops/{cropId}/varieties")
    @Operation(summary = "List sample varieties for a crop")
    public ApiResponse<List<CropVarietyResponse>> varieties(@PathVariable UUID cropId) {
        return ApiResponse.ok(cropMasterService.listVarieties(cropId));
    }

    @GetMapping("/crops/{cropId}/stages")
    @Operation(summary = "List growth stages for a crop")
    public ApiResponse<List<CropStageResponse>> stages(@PathVariable UUID cropId) {
        return ApiResponse.ok(cropMasterService.listStages(cropId));
    }

    @GetMapping("/seasons")
    @Operation(summary = "List cultivation seasons")
    public ApiResponse<List<SeasonResponse>> seasons() {
        return ApiResponse.ok(cropMasterService.listSeasons());
    }
}
