package com.agriconnect.farmer.controller;

import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.common.security.SecurityUtils;
import com.agriconnect.farmer.dto.FarmerProfileResponse;
import com.agriconnect.farmer.dto.FarmerRegistrationRequest;
import com.agriconnect.farmer.dto.UpdateFarmerRequest;
import com.agriconnect.farmer.service.FarmerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/farmers")
@Tag(name = "Farmers", description = "Farmer registration and profile management")
public class FarmerController {

    private final FarmerService farmerService;

    public FarmerController(FarmerService farmerService) {
        this.farmerService = farmerService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register farmer profile for the authenticated user")
    public ApiResponse<FarmerProfileResponse> register(@Valid @RequestBody FarmerRegistrationRequest request) {
        return ApiResponse.ok("Farmer registered successfully",
                farmerService.registerFarmer(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/me")
    @Operation(summary = "Get current farmer profile")
    public ApiResponse<FarmerProfileResponse> getMe() {
        return ApiResponse.ok(farmerService.getMyProfile(SecurityUtils.currentUserId()));
    }

    @PutMapping("/me")
    @Operation(summary = "Update current farmer profile")
    public ApiResponse<FarmerProfileResponse> updateMe(@Valid @RequestBody UpdateFarmerRequest request) {
        return ApiResponse.ok("Farmer profile updated",
                farmerService.updateMyProfile(SecurityUtils.currentUserId(), request));
    }
}
