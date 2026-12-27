package com.agriconnect.crop.service;

import com.agriconnect.crop.dto.CropResponse;
import com.agriconnect.crop.dto.CropVarietyResponse;
import com.agriconnect.crop.dto.SeasonResponse;
import com.agriconnect.crop.repository.CropRepository;
import com.agriconnect.crop.repository.CropVarietyRepository;
import com.agriconnect.crop.repository.CultivationSeasonRepository;
import com.agriconnect.cropstage.dto.CropStageResponse;
import com.agriconnect.cropstage.repository.CropStageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class CropMasterService {

    private final CropRepository cropRepository;
    private final CropVarietyRepository cropVarietyRepository;
    private final CultivationSeasonRepository seasonRepository;
    private final CropStageRepository cropStageRepository;

    public CropMasterService(CropRepository cropRepository,
                             CropVarietyRepository cropVarietyRepository,
                             CultivationSeasonRepository seasonRepository,
                             CropStageRepository cropStageRepository) {
        this.cropRepository = cropRepository;
        this.cropVarietyRepository = cropVarietyRepository;
        this.seasonRepository = seasonRepository;
        this.cropStageRepository = cropStageRepository;
    }

    @Transactional(readOnly = true)
    public List<CropResponse> listCrops() {
        return cropRepository.findByActiveTrueOrderByNameEnAsc().stream()
                .map(c -> new CropResponse(c.getId(), c.getCode(), c.getNameEn(), c.getNameTe(),
                        c.getScientificName(), c.getCategory(), c.getTypicalDurationDays()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CropVarietyResponse> listVarieties(UUID cropId) {
        return cropVarietyRepository.findByCropIdAndActiveTrueOrderByNameEnAsc(cropId).stream()
                .map(v -> new CropVarietyResponse(v.getId(), v.getCrop().getId(), v.getCode(),
                        v.getNameEn(), v.getNameTe(), v.getDurationDays(), v.isSampleData()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CropStageResponse> listStages(UUID cropId) {
        return cropStageRepository.findByCropIdAndActiveTrueOrderBySequenceOrderAsc(cropId).stream()
                .map(s -> new CropStageResponse(s.getId(), s.getCrop().getId(), s.getCode(),
                        s.getNameEn(), s.getNameTe(), s.getSequenceOrder(),
                        s.getTypicalDayFrom(), s.getTypicalDayTo()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SeasonResponse> listSeasons() {
        return seasonRepository.findByActiveTrueOrderByNameEnAsc().stream()
                .map(s -> new SeasonResponse(s.getId(), s.getCode(), s.getNameEn(), s.getNameTe(),
                        s.getStartMonth(), s.getEndMonth()))
                .toList();
    }
}
