package com.agriconnect.cultivation.dto;

import com.agriconnect.cropactivity.dto.CropActivityResponse;
import com.agriconnect.cropstage.dto.StageHistoryResponse;
import com.agriconnect.fertilizerhistory.dto.FertilizerApplicationResponse;
import com.agriconnect.fertilizerhistory.dto.TreatmentResponse;

import java.util.List;
import java.util.UUID;

public record CultivationHistoryResponse(
        UUID fieldCropId,
        CultivationResponse cultivation,
        List<StageHistoryResponse> stageHistory,
        List<CropActivityResponse> activities,
        List<FertilizerApplicationResponse> fertilizerApplications,
        List<TreatmentResponse> treatments
) {
}
