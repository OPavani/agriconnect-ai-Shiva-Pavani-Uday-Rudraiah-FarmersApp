package com.agriconnect.cultivation.controller;

import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.common.security.SecurityUtils;
import com.agriconnect.cropactivity.dto.CreateCropActivityRequest;
import com.agriconnect.cropactivity.dto.CropActivityResponse;
import com.agriconnect.cropstage.dto.RecordStageHistoryRequest;
import com.agriconnect.cropstage.dto.StageHistoryResponse;
import com.agriconnect.cultivation.dto.*;
import com.agriconnect.cultivation.service.CultivationService;
import com.agriconnect.fertilizerhistory.dto.CreateFertilizerApplicationRequest;
import com.agriconnect.fertilizerhistory.dto.CreateTreatmentRequest;
import com.agriconnect.fertilizerhistory.dto.FertilizerApplicationResponse;
import com.agriconnect.fertilizerhistory.dto.TreatmentResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Crop Cultivations", description = "Central field_crop_id cultivation records and crop history")
public class CultivationController {

    private final CultivationService cultivationService;

    public CultivationController(CultivationService cultivationService) {
        this.cultivationService = cultivationService;
    }

    @PostMapping("/fields/{fieldId}/cultivations")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a crop cultivation record on a field")
    public ApiResponse<CultivationResponse> create(@PathVariable UUID fieldId,
                                                   @Valid @RequestBody CreateCultivationRequest request) {
        return ApiResponse.ok("Crop cultivation registered",
                cultivationService.createCultivation(SecurityUtils.currentUserId(), fieldId, request));
    }

    @GetMapping("/fields/{fieldId}/cultivations")
    @Operation(summary = "List crop cultivations in a field")
    public ApiResponse<List<CultivationResponse>> listForField(@PathVariable UUID fieldId) {
        return ApiResponse.ok(cultivationService.listCultivationsForField(SecurityUtils.currentUserId(), fieldId));
    }

    @GetMapping("/cultivations/{fieldCropId}")
    @Operation(summary = "Get cultivation details by fieldCropId")
    public ApiResponse<CultivationResponse> get(@PathVariable UUID fieldCropId) {
        return ApiResponse.ok(cultivationService.getCultivation(SecurityUtils.currentUserId(), fieldCropId));
    }

    @PutMapping("/cultivations/{fieldCropId}")
    @Operation(summary = "Update cultivation details and re-validate field area")
    public ApiResponse<CultivationResponse> update(@PathVariable UUID fieldCropId,
                                                   @Valid @RequestBody UpdateCultivationRequest request) {
        return ApiResponse.ok("Cultivation updated",
                cultivationService.updateCultivation(SecurityUtils.currentUserId(), fieldCropId, request));
    }

    @PatchMapping("/cultivations/{fieldCropId}/status")
    @Operation(summary = "Update cultivation lifecycle status")
    public ApiResponse<CultivationResponse> updateStatus(@PathVariable UUID fieldCropId,
                                                         @Valid @RequestBody UpdateCultivationStatusRequest request) {
        return ApiResponse.ok("Cultivation status updated",
                cultivationService.updateStatus(SecurityUtils.currentUserId(), fieldCropId, request));
    }

    @PostMapping("/cultivations/{fieldCropId}/stage-history")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record a crop growth stage observation")
    public ApiResponse<StageHistoryResponse> recordStage(@PathVariable UUID fieldCropId,
                                                         @Valid @RequestBody RecordStageHistoryRequest request) {
        return ApiResponse.ok("Stage history recorded",
                cultivationService.recordStageHistory(SecurityUtils.currentUserId(), fieldCropId, request));
    }

    @GetMapping("/cultivations/{fieldCropId}/history")
    @Operation(summary = "Get unified crop history (stages, activities, fertilizer applications, treatments)")
    public ApiResponse<CultivationHistoryResponse> getHistory(@PathVariable UUID fieldCropId) {
        return ApiResponse.ok(cultivationService.getHistory(SecurityUtils.currentUserId(), fieldCropId));
    }

    @PostMapping("/cultivations/{fieldCropId}/activities")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Log a crop activity")
    public ApiResponse<CropActivityResponse> recordActivity(@PathVariable UUID fieldCropId,
                                                            @Valid @RequestBody CreateCropActivityRequest request) {
        return ApiResponse.ok("Activity recorded",
                cultivationService.recordActivity(SecurityUtils.currentUserId(), fieldCropId, request));
    }

    @PostMapping("/cultivations/{fieldCropId}/fertilizer-applications")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record an actual fertilizer application (independent from marketplace purchases)")
    public ApiResponse<FertilizerApplicationResponse> recordFertilizer(
            @PathVariable UUID fieldCropId,
            @Valid @RequestBody CreateFertilizerApplicationRequest request) {
        return ApiResponse.ok("Fertilizer application recorded",
                cultivationService.recordFertilizerApplication(SecurityUtils.currentUserId(), fieldCropId, request));
    }

    @PostMapping("/cultivations/{fieldCropId}/treatments")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Record a crop treatment")
    public ApiResponse<TreatmentResponse> recordTreatment(@PathVariable UUID fieldCropId,
                                                          @Valid @RequestBody CreateTreatmentRequest request) {
        return ApiResponse.ok("Treatment recorded",
                cultivationService.recordTreatment(SecurityUtils.currentUserId(), fieldCropId, request));
    }
}
