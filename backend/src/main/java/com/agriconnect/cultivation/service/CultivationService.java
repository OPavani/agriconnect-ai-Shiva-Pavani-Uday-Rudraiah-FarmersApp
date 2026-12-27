package com.agriconnect.cultivation.service;

import com.agriconnect.common.audit.AuditService;
import com.agriconnect.common.exception.BadRequestException;
import com.agriconnect.common.exception.ForbiddenException;
import com.agriconnect.common.exception.ResourceNotFoundException;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.common.util.AreaUnitConverter;
import com.agriconnect.crop.entity.Crop;
import com.agriconnect.crop.entity.CropVariety;
import com.agriconnect.crop.entity.CultivationSeason;
import com.agriconnect.crop.repository.CropRepository;
import com.agriconnect.crop.repository.CropVarietyRepository;
import com.agriconnect.crop.repository.CultivationSeasonRepository;
import com.agriconnect.cropactivity.dto.CreateCropActivityRequest;
import com.agriconnect.cropactivity.dto.CropActivityResponse;
import com.agriconnect.cropactivity.entity.CropActivityHistory;
import com.agriconnect.cropactivity.repository.CropActivityHistoryRepository;
import com.agriconnect.cropstage.dto.RecordStageHistoryRequest;
import com.agriconnect.cropstage.dto.StageHistoryResponse;
import com.agriconnect.cropstage.entity.CropStage;
import com.agriconnect.cropstage.entity.FieldCropStageHistory;
import com.agriconnect.cropstage.repository.CropStageRepository;
import com.agriconnect.cropstage.repository.FieldCropStageHistoryRepository;
import com.agriconnect.cultivation.dto.*;
import com.agriconnect.cultivation.entity.CultivationStatus;
import com.agriconnect.cultivation.entity.FieldCrop;
import com.agriconnect.cultivation.mapper.CultivationMapper;
import com.agriconnect.cultivation.repository.FieldCropRepository;
import com.agriconnect.cultivation.validator.CultivationAreaValidator;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.farmer.service.FarmerService;
import com.agriconnect.fertilizerhistory.dto.CreateFertilizerApplicationRequest;
import com.agriconnect.fertilizerhistory.dto.CreateTreatmentRequest;
import com.agriconnect.fertilizerhistory.dto.FertilizerApplicationResponse;
import com.agriconnect.fertilizerhistory.dto.TreatmentResponse;
import com.agriconnect.fertilizerhistory.entity.FertilizerApplicationHistory;
import com.agriconnect.fertilizerhistory.entity.TreatmentHistory;
import com.agriconnect.fertilizerhistory.repository.FertilizerApplicationHistoryRepository;
import com.agriconnect.fertilizerhistory.repository.TreatmentHistoryRepository;
import com.agriconnect.field.entity.Field;
import com.agriconnect.field.service.FieldService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class CultivationService {

    private final FieldCropRepository fieldCropRepository;
    private final FieldService fieldService;
    private final FarmerService farmerService;
    private final CropRepository cropRepository;
    private final CropVarietyRepository cropVarietyRepository;
    private final CultivationSeasonRepository seasonRepository;
    private final CropStageRepository cropStageRepository;
    private final FieldCropStageHistoryRepository stageHistoryRepository;
    private final CropActivityHistoryRepository activityHistoryRepository;
    private final FertilizerApplicationHistoryRepository fertilizerHistoryRepository;
    private final TreatmentHistoryRepository treatmentHistoryRepository;
    private final CultivationAreaValidator areaValidator;
    private final CultivationMapper cultivationMapper;
    private final AuditService auditService;

    public CultivationService(FieldCropRepository fieldCropRepository,
                              FieldService fieldService,
                              FarmerService farmerService,
                              CropRepository cropRepository,
                              CropVarietyRepository cropVarietyRepository,
                              CultivationSeasonRepository seasonRepository,
                              CropStageRepository cropStageRepository,
                              FieldCropStageHistoryRepository stageHistoryRepository,
                              CropActivityHistoryRepository activityHistoryRepository,
                              FertilizerApplicationHistoryRepository fertilizerHistoryRepository,
                              TreatmentHistoryRepository treatmentHistoryRepository,
                              CultivationAreaValidator areaValidator,
                              CultivationMapper cultivationMapper,
                              AuditService auditService) {
        this.fieldCropRepository = fieldCropRepository;
        this.fieldService = fieldService;
        this.farmerService = farmerService;
        this.cropRepository = cropRepository;
        this.cropVarietyRepository = cropVarietyRepository;
        this.seasonRepository = seasonRepository;
        this.cropStageRepository = cropStageRepository;
        this.stageHistoryRepository = stageHistoryRepository;
        this.activityHistoryRepository = activityHistoryRepository;
        this.fertilizerHistoryRepository = fertilizerHistoryRepository;
        this.treatmentHistoryRepository = treatmentHistoryRepository;
        this.areaValidator = areaValidator;
        this.cultivationMapper = cultivationMapper;
        this.auditService = auditService;
    }

    @Transactional
    public CultivationResponse createCultivation(UUID userId, UUID fieldId, CreateCultivationRequest request) {
        // Lock field row to prevent concurrent over-allocation
        Field field = fieldService.requireOwnedFieldForUpdate(userId, fieldId);

        if (request.expectedHarvestDate() != null && request.expectedHarvestDate().isBefore(request.sowingDate())) {
            throw new BadRequestException("cultivation.invalid_dates",
                    "Expected harvest date cannot be before sowing date");
        }

        CultivationStatus status = request.status() != null ? request.status() : CultivationStatus.ACTIVE;
        BigDecimal requestedAcres = AreaUnitConverter.toAcres(request.cultivatedArea(), request.areaUnit());
        areaValidator.validateAllocation(field, requestedAcres, status, null);

        Crop crop = cropRepository.findById(request.cropId())
                .orElseThrow(() -> new ResourceNotFoundException("CROP_NOT_FOUND", "Crop not found"));
        CropVariety variety = resolveVariety(request.varietyId(), crop.getId());
        CultivationSeason season = resolveSeason(request.seasonId());
        CropStage initialStage = resolveStage(request.currentStageId(), crop.getId());

        FieldCrop fc = new FieldCrop();
        fc.setField(field);
        fc.setCrop(crop);
        fc.setVariety(variety);
        fc.setSeason(season);
        fc.setSeasonYear(request.seasonYear() != null ? request.seasonYear() : request.sowingDate().getYear());
        fc.setCurrentStage(initialStage);
        fc.setCultivatedArea(request.cultivatedArea());
        fc.setAreaUnit(request.areaUnit());
        fc.setCultivatedAreaAcres(requestedAcres);
        fc.setSowingDate(request.sowingDate());
        fc.setExpectedHarvestDate(request.expectedHarvestDate());
        fc.setStatus(status);
        fc.setNotes(request.notes());
        fc.setActive(status.occupiesFieldArea());

        FieldCrop saved = fieldCropRepository.save(fc);

        if (initialStage != null) {
            FieldCropStageHistory sh = new FieldCropStageHistory();
            sh.setFieldCrop(saved);
            sh.setStage(initialStage);
            sh.setObservedDate(request.sowingDate());
            sh.setNotes("Initial crop stage recorded on registration");
            sh.setRecordedBy(userId);
            stageHistoryRepository.save(sh);
        }

        auditService.record(userId, "ROLE_FARMER", "CULTIVATION_CREATED", "field_crops",
                saved.getFieldCropId(), Map.of(
                        "fieldId", fieldId.toString(),
                        "crop", crop.getCode(),
                        "acres", requestedAcres.toPlainString()
                ));
        return cultivationMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CultivationResponse> listCultivationsForField(UUID userId, UUID fieldId) {
        fieldService.requireOwnedField(userId, fieldId);
        return fieldCropRepository.findByFieldIdAndDeletedAtIsNullOrderBySowingDateDesc(fieldId).stream()
                .map(cultivationMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CultivationResponse getCultivation(UUID userId, UUID fieldCropId) {
        return cultivationMapper.toResponse(requireOwnedCultivation(userId, fieldCropId));
    }

    @Transactional
    public CultivationResponse updateCultivation(UUID userId, UUID fieldCropId, UpdateCultivationRequest request) {
        FieldCrop fc = requireOwnedCultivation(userId, fieldCropId);
        Field lockedField = fieldService.requireOwnedFieldForUpdate(userId, fc.getField().getId());

        AreaUnit unit = request.areaUnit() != null ? request.areaUnit() : fc.getAreaUnit();
        BigDecimal area = request.cultivatedArea() != null ? request.cultivatedArea() : fc.getCultivatedArea();
        BigDecimal newAcres = AreaUnitConverter.toAcres(area, unit);
        areaValidator.validateAllocation(lockedField, newAcres, fc.getStatus(), fc.getFieldCropId());

        LocalDate sowingDate = request.sowingDate() != null ? request.sowingDate() : fc.getSowingDate();
        LocalDate expectedHarvest = request.expectedHarvestDate() != null
                ? request.expectedHarvestDate() : fc.getExpectedHarvestDate();
        if (expectedHarvest != null && expectedHarvest.isBefore(sowingDate)) {
            throw new BadRequestException("cultivation.invalid_dates",
                    "Expected harvest date cannot be before sowing date");
        }

        if (request.varietyId() != null) {
            fc.setVariety(resolveVariety(request.varietyId(), fc.getCrop().getId()));
        }
        if (request.seasonId() != null) {
            fc.setSeason(resolveSeason(request.seasonId()));
        }
        if (request.seasonYear() != null) {
            fc.setSeasonYear(request.seasonYear());
        }
        fc.setAreaUnit(unit);
        fc.setCultivatedArea(area);
        fc.setCultivatedAreaAcres(newAcres);
        fc.setSowingDate(sowingDate);
        fc.setExpectedHarvestDate(expectedHarvest);
        if (request.actualHarvestDate() != null) {
            fc.setActualHarvestDate(request.actualHarvestDate());
        }
        if (request.notes() != null) {
            fc.setNotes(request.notes());
        }
        return cultivationMapper.toResponse(fieldCropRepository.save(fc));
    }

    @Transactional
    public CultivationResponse updateStatus(UUID userId, UUID fieldCropId, UpdateCultivationStatusRequest request) {
        FieldCrop fc = requireOwnedCultivation(userId, fieldCropId);
        if (request.status().occupiesFieldArea() && !fc.getStatus().occupiesFieldArea()) {
            Field lockedField = fieldService.requireOwnedFieldForUpdate(userId, fc.getField().getId());
            areaValidator.validateAllocation(lockedField, fc.getCultivatedAreaAcres(), request.status(), fc.getFieldCropId());
        }
        fc.setStatus(request.status());
        fc.setActive(request.status().occupiesFieldArea());
        if (request.actualHarvestDate() != null) {
            fc.setActualHarvestDate(request.actualHarvestDate());
        } else if (request.status() == CultivationStatus.HARVESTED && fc.getActualHarvestDate() == null) {
            fc.setActualHarvestDate(LocalDate.now());
        }
        if (request.notes() != null) {
            fc.setNotes(request.notes());
        }
        FieldCrop saved = fieldCropRepository.save(fc);
        auditService.record(userId, "ROLE_FARMER", "CULTIVATION_STATUS_UPDATED", "field_crops",
                saved.getFieldCropId(), Map.of("status", saved.getStatus().name()));
        return cultivationMapper.toResponse(saved);
    }

    @Transactional
    public StageHistoryResponse recordStageHistory(UUID userId, UUID fieldCropId, RecordStageHistoryRequest request) {
        FieldCrop fc = requireOwnedCultivation(userId, fieldCropId);
        CropStage stage = resolveStage(request.stageId(), fc.getCrop().getId());
        if (stage == null) {
            throw new ResourceNotFoundException("CROP_STAGE_NOT_FOUND", "Crop stage not found");
        }
        fc.setCurrentStage(stage);
        fieldCropRepository.save(fc);

        FieldCropStageHistory sh = new FieldCropStageHistory();
        sh.setFieldCrop(fc);
        sh.setStage(stage);
        sh.setObservedDate(request.observedDate());
        sh.setNotes(request.notes());
        sh.setRecordedBy(userId);
        FieldCropStageHistory saved = stageHistoryRepository.save(sh);
        return toStageHistoryResponse(saved);
    }

    @Transactional
    public CropActivityResponse recordActivity(UUID userId, UUID fieldCropId, CreateCropActivityRequest request) {
        FieldCrop fc = requireOwnedCultivation(userId, fieldCropId);
        CropActivityHistory entity = new CropActivityHistory();
        entity.setFieldCrop(fc);
        entity.setActivityType(request.activityType().trim().toUpperCase());
        entity.setActivityDate(request.activityDate());
        entity.setDescription(request.description().trim());
        entity.setCostAmount(request.costAmount());
        entity.setRecordedBy(userId);
        return toActivityResponse(activityHistoryRepository.save(entity));
    }

    @Transactional
    public FertilizerApplicationResponse recordFertilizerApplication(UUID userId,
                                                                     UUID fieldCropId,
                                                                     CreateFertilizerApplicationRequest request) {
        FieldCrop fc = requireOwnedCultivation(userId, fieldCropId);
        FertilizerApplicationHistory entity = new FertilizerApplicationHistory();
        entity.setFieldCrop(fc);
        entity.setFertilizerName(request.fertilizerName().trim());
        entity.setBrandName(request.brandName());
        entity.setQuantity(request.quantity());
        entity.setQuantityUnit(request.quantityUnit());
        entity.setApplicationMethod(request.applicationMethod());
        entity.setApplicationDate(request.applicationDate());
        entity.setNotes(request.notes());
        entity.setRecordedBy(userId);
        return toFertilizerResponse(fertilizerHistoryRepository.save(entity));
    }

    @Transactional
    public TreatmentResponse recordTreatment(UUID userId, UUID fieldCropId, CreateTreatmentRequest request) {
        FieldCrop fc = requireOwnedCultivation(userId, fieldCropId);
        TreatmentHistory entity = new TreatmentHistory();
        entity.setFieldCrop(fc);
        entity.setTreatmentType(request.treatmentType().trim().toUpperCase());
        entity.setProductName(request.productName().trim());
        entity.setTargetIssue(request.targetIssue());
        entity.setQuantity(request.quantity());
        entity.setQuantityUnit(request.quantityUnit());
        entity.setApplicationMethod(request.applicationMethod());
        entity.setTreatmentDate(request.treatmentDate());
        entity.setOutcomeNotes(request.outcomeNotes());
        entity.setRecordedBy(userId);
        return toTreatmentResponse(treatmentHistoryRepository.save(entity));
    }

    @Transactional(readOnly = true)
    public CultivationHistoryResponse getHistory(UUID userId, UUID fieldCropId) {
        FieldCrop fc = requireOwnedCultivation(userId, fieldCropId);
        List<StageHistoryResponse> stages = stageHistoryRepository
                .findByFieldCropFieldCropIdOrderByObservedDateDescCreatedAtDesc(fieldCropId).stream()
                .map(this::toStageHistoryResponse)
                .toList();
        List<CropActivityResponse> activities = activityHistoryRepository
                .findByFieldCropFieldCropIdOrderByActivityDateDescCreatedAtDesc(fieldCropId).stream()
                .map(this::toActivityResponse)
                .toList();
        List<FertilizerApplicationResponse> fertilizers = fertilizerHistoryRepository
                .findByFieldCropFieldCropIdOrderByApplicationDateDescCreatedAtDesc(fieldCropId).stream()
                .map(this::toFertilizerResponse)
                .toList();
        List<TreatmentResponse> treatments = treatmentHistoryRepository
                .findByFieldCropFieldCropIdOrderByTreatmentDateDescCreatedAtDesc(fieldCropId).stream()
                .map(this::toTreatmentResponse)
                .toList();
        return new CultivationHistoryResponse(
                fieldCropId,
                cultivationMapper.toResponse(fc),
                stages,
                activities,
                fertilizers,
                treatments
        );
    }

    @Transactional(readOnly = true)
    public FieldCrop requireOwnedCultivation(UUID userId, UUID fieldCropId) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        FieldCrop fc = fieldCropRepository.findByFieldCropIdAndDeletedAtIsNull(fieldCropId)
                .orElseThrow(() -> new ResourceNotFoundException("cultivation.not_found",
                        "Crop cultivation record not found"));
        if (!fc.getField().getFarm().getFarmer().getId().equals(farmer.getId())) {
            throw new ForbiddenException("resource.forbidden",
                    "You do not have permission to access this crop cultivation record");
        }
        return fc;
    }

    private CropVariety resolveVariety(UUID varietyId, UUID cropId) {
        if (varietyId == null) return null;
        CropVariety variety = cropVarietyRepository.findById(varietyId)
                .orElseThrow(() -> new ResourceNotFoundException("VARIETY_NOT_FOUND", "Crop variety not found"));
        if (!variety.getCrop().getId().equals(cropId)) {
            throw new BadRequestException("VARIETY_CROP_MISMATCH", "Selected variety does not belong to this crop");
        }
        return variety;
    }

    private CultivationSeason resolveSeason(UUID seasonId) {
        if (seasonId == null) return null;
        return seasonRepository.findById(seasonId)
                .orElseThrow(() -> new ResourceNotFoundException("SEASON_NOT_FOUND", "Season not found"));
    }

    private CropStage resolveStage(UUID stageId, UUID cropId) {
        if (stageId == null) return null;
        CropStage stage = cropStageRepository.findById(stageId)
                .orElseThrow(() -> new ResourceNotFoundException("CROP_STAGE_NOT_FOUND", "Crop stage not found"));
        if (!stage.getCrop().getId().equals(cropId)) {
            throw new BadRequestException("STAGE_CROP_MISMATCH", "Selected stage does not belong to this crop");
        }
        return stage;
    }

    private StageHistoryResponse toStageHistoryResponse(FieldCropStageHistory sh) {
        return new StageHistoryResponse(
                sh.getId(),
                sh.getFieldCrop().getFieldCropId(),
                sh.getStage().getId(),
                sh.getStage().getNameEn(),
                sh.getStage().getNameTe(),
                sh.getObservedDate(),
                sh.getNotes(),
                sh.getCreatedAt()
        );
    }

    private CropActivityResponse toActivityResponse(CropActivityHistory a) {
        return new CropActivityResponse(
                a.getId(),
                a.getFieldCrop().getFieldCropId(),
                a.getActivityType(),
                a.getActivityDate(),
                a.getDescription(),
                a.getCostAmount(),
                a.getCreatedAt()
        );
    }

    private FertilizerApplicationResponse toFertilizerResponse(FertilizerApplicationHistory f) {
        return new FertilizerApplicationResponse(
                f.getId(),
                f.getFieldCrop().getFieldCropId(),
                f.getFertilizerName(),
                f.getBrandName(),
                f.getQuantity(),
                f.getQuantityUnit(),
                f.getApplicationMethod(),
                f.getApplicationDate(),
                f.getNotes(),
                f.getCreatedAt()
        );
    }

    private TreatmentResponse toTreatmentResponse(TreatmentHistory t) {
        return new TreatmentResponse(
                t.getId(),
                t.getFieldCrop().getFieldCropId(),
                t.getTreatmentType(),
                t.getProductName(),
                t.getTargetIssue(),
                t.getQuantity(),
                t.getQuantityUnit(),
                t.getApplicationMethod(),
                t.getTreatmentDate(),
                t.getOutcomeNotes(),
                t.getCreatedAt()
        );
    }
}
