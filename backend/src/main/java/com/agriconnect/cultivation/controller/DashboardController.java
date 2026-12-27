package com.agriconnect.cultivation.controller;

import com.agriconnect.common.dto.ApiResponse;
import com.agriconnect.common.security.SecurityUtils;
import com.agriconnect.cultivation.dto.CultivationResponse;
import com.agriconnect.cultivation.dto.DashboardReminderResponse;
import com.agriconnect.cultivation.dto.FarmerDashboardResponse;
import com.agriconnect.cultivation.service.FarmerDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/dashboard/farmer")
@Tag(name = "Farmer Dashboard", description = "Crop-centric farmer overview, active crops, and reminders")
public class DashboardController {

    private final FarmerDashboardService dashboardService;

    public DashboardController(FarmerDashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @Operation(summary = "Get crop-centric farmer dashboard summary")
    public ApiResponse<FarmerDashboardResponse> dashboard() {
        return ApiResponse.ok(dashboardService.getDashboard(SecurityUtils.currentUserId()));
    }

    @GetMapping("/crops")
    @Operation(summary = "List all crop cultivations across the farmer's fields")
    public ApiResponse<List<CultivationResponse>> crops() {
        return ApiResponse.ok(dashboardService.listFarmerCrops(SecurityUtils.currentUserId()));
    }

    @GetMapping("/reminders")
    @Operation(summary = "List upcoming agricultural reminders")
    public ApiResponse<List<DashboardReminderResponse>> reminders() {
        return ApiResponse.ok(dashboardService.listReminders(SecurityUtils.currentUserId()));
    }
}
