package com.agriconnect.cultivation.service;

import com.agriconnect.cultivation.dto.CultivationResponse;
import com.agriconnect.cultivation.dto.DashboardReminderResponse;
import com.agriconnect.cultivation.dto.FarmerDashboardResponse;
import com.agriconnect.cultivation.entity.CultivationStatus;
import com.agriconnect.cultivation.entity.FieldCrop;
import com.agriconnect.cultivation.mapper.CultivationMapper;
import com.agriconnect.cultivation.repository.FieldCropRepository;
import com.agriconnect.farm.repository.FarmRepository;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.farmer.service.FarmerService;
import com.agriconnect.field.repository.FieldRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class FarmerDashboardService {

    private static final List<CultivationStatus> ACTIVE_STATUSES =
            List.of(CultivationStatus.PLANNED, CultivationStatus.ACTIVE);

    private final FarmerService farmerService;
    private final FarmRepository farmRepository;
    private final FieldRepository fieldRepository;
    private final FieldCropRepository fieldCropRepository;
    private final CultivationMapper cultivationMapper;

    public FarmerDashboardService(FarmerService farmerService,
                                  FarmRepository farmRepository,
                                  FieldRepository fieldRepository,
                                  FieldCropRepository fieldCropRepository,
                                  CultivationMapper cultivationMapper) {
        this.farmerService = farmerService;
        this.farmRepository = farmRepository;
        this.fieldRepository = fieldRepository;
        this.fieldCropRepository = fieldCropRepository;
        this.cultivationMapper = cultivationMapper;
    }

    @Transactional(readOnly = true)
    public FarmerDashboardResponse getDashboard(UUID userId) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        long totalFarms = farmRepository.countByFarmerIdAndDeletedAtIsNull(farmer.getId());
        long totalFields = fieldRepository.countByFarmerId(farmer.getId());
        List<FieldCrop> activeEntities = fieldCropRepository.findByFarmerIdAndStatuses(farmer.getId(), ACTIVE_STATUSES);

        BigDecimal totalCultivatedAcres = activeEntities.stream()
                .map(FieldCrop::getCultivatedAreaAcres)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<CultivationResponse> activeCrops = activeEntities.stream()
                .map(cultivationMapper::toResponse)
                .toList();

        List<DashboardReminderResponse> reminders = buildReminders(activeEntities);

        return new FarmerDashboardResponse(
                farmer.getId(),
                farmer.getFullName(),
                farmer.getFarmerCode(),
                totalFarms,
                totalFields,
                activeCrops.size(),
                totalCultivatedAcres,
                activeCrops,
                reminders
        );
    }

    @Transactional(readOnly = true)
    public List<CultivationResponse> listFarmerCrops(UUID userId) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        return fieldCropRepository.findByFarmerIdAndStatuses(farmer.getId(), List.of(CultivationStatus.values())).stream()
                .map(cultivationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DashboardReminderResponse> listReminders(UUID userId) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        List<FieldCrop> activeEntities = fieldCropRepository.findByFarmerIdAndStatuses(farmer.getId(), ACTIVE_STATUSES);
        return buildReminders(activeEntities);
    }

    private List<DashboardReminderResponse> buildReminders(List<FieldCrop> activeCrops) {
        List<DashboardReminderResponse> reminders = new ArrayList<>();
        LocalDate today = LocalDate.now();
        LocalDate horizon = today.plusDays(14);
        for (FieldCrop fc : activeCrops) {
            if (fc.getCurrentStage() == null) {
                reminders.add(new DashboardReminderResponse(
                        fc.getFieldCropId(),
                        fc.getCrop().getNameEn(),
                        fc.getCrop().getNameTe(),
                        "STAGE_UPDATE",
                        "Update current growth stage for " + fc.getCrop().getNameEn(),
                        fc.getCrop().getNameTe() + " పంట ప్రస్తుత దశను నమోదు చేయండి",
                        today
                ));
            }
            if (fc.getExpectedHarvestDate() != null
                    && !fc.getExpectedHarvestDate().isBefore(today)
                    && !fc.getExpectedHarvestDate().isAfter(horizon)) {
                reminders.add(new DashboardReminderResponse(
                        fc.getFieldCropId(),
                        fc.getCrop().getNameEn(),
                        fc.getCrop().getNameTe(),
                        "HARVEST_APPROACHING",
                        "Expected harvest approaching for " + fc.getCrop().getNameEn(),
                        fc.getCrop().getNameTe() + " పంట కోత తేదీ సమీపిస్తోంది",
                        fc.getExpectedHarvestDate()
                ));
            }
        }
        return reminders;
    }
}
