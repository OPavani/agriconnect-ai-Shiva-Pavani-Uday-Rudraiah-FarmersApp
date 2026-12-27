package com.agriconnect.farm.controller;

import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.common.security.SecurityUtils;
import com.agriconnect.farm.dto.CreateFarmRequest;
import com.agriconnect.farm.dto.FarmResponse;
import com.agriconnect.farm.dto.UpdateFarmRequest;
import com.agriconnect.farm.service.FarmService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/farms")
@Tag(name = "Farms", description = "Farmer farm management")
public class FarmController {

    private final FarmService farmService;

    public FarmController(FarmService farmService) {
        this.farmService = farmService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new farm")
    public ApiResponse<FarmResponse> create(@Valid @RequestBody CreateFarmRequest request) {
        return ApiResponse.ok("Farm created", farmService.createFarm(SecurityUtils.currentUserId(), request));
    }

    @GetMapping
    @Operation(summary = "List farms belonging to the authenticated farmer")
    public ApiResponse<List<FarmResponse>> list() {
        return ApiResponse.ok(farmService.listMyFarms(SecurityUtils.currentUserId()));
    }

    @GetMapping("/{farmId}")
    @Operation(summary = "Get farm details by ID")
    public ApiResponse<FarmResponse> get(@PathVariable UUID farmId) {
        return ApiResponse.ok(farmService.getFarm(SecurityUtils.currentUserId(), farmId));
    }

    @PutMapping("/{farmId}")
    @Operation(summary = "Update a farm")
    public ApiResponse<FarmResponse> update(@PathVariable UUID farmId,
                                            @Valid @RequestBody UpdateFarmRequest request) {
        return ApiResponse.ok("Farm updated", farmService.updateFarm(SecurityUtils.currentUserId(), farmId, request));
    }
}
