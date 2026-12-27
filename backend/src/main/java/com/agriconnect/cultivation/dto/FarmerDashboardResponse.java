package com.agriconnect.cultivation.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

public record FarmerDashboardResponse(
        UUID farmerId,
        String farmerName,
        String farmerCode,
        long totalFarms,
        long totalFields,
        long activeCropCount,
        BigDecimal totalCultivatedAcres,
        List<CultivationResponse> activeCrops,
        List<DashboardReminderResponse> upcomingReminders
) {
}
