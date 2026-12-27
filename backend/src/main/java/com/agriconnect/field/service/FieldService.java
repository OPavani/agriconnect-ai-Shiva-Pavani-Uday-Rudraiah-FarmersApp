package com.agriconnect.field.service;

import com.agriconnect.common.audit.AuditService;
import com.agriconnect.common.exception.BadRequestException;
import com.agriconnect.common.exception.ForbiddenException;
import com.agriconnect.common.exception.ResourceNotFoundException;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.common.util.AreaUnitConverter;
import com.agriconnect.farm.entity.Farm;
import com.agriconnect.farm.entity.IrrigationType;
import com.agriconnect.farm.entity.SoilType;
import com.agriconnect.farm.repository.IrrigationTypeRepository;
import com.agriconnect.farm.repository.SoilTypeRepository;
import com.agriconnect.farm.service.FarmService;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.farmer.service.FarmerService;
import com.agriconnect.field.dto.CreateFieldRequest;
import com.agriconnect.field.dto.FieldResponse;
import com.agriconnect.field.dto.UpdateFieldRequest;
import com.agriconnect.field.entity.Field;
import com.agriconnect.field.mapper.FieldMapper;
import com.agriconnect.field.repository.FieldRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FieldService {

    private final FieldRepository fieldRepository;
    private final FarmService farmService;
    private final FarmerService farmerService;
    private final SoilTypeRepository soilTypeRepository;
    private final IrrigationTypeRepository irrigationTypeRepository;
    private final FieldMapper fieldMapper;
    private final AuditService auditService;

    public FieldService(FieldRepository fieldRepository,
                        FarmService farmService,
                        FarmerService farmerService,
                        SoilTypeRepository soilTypeRepository,
                        IrrigationTypeRepository irrigationTypeRepository,
                        FieldMapper fieldMapper,
                        AuditService auditService) {
        this.fieldRepository = fieldRepository;
        this.farmService = farmService;
        this.farmerService = farmerService;
        this.soilTypeRepository = soilTypeRepository;
        this.irrigationTypeRepository = irrigationTypeRepository;
        this.fieldMapper = fieldMapper;
        this.auditService = auditService;
    }

    @Transactional
    public FieldResponse createField(UUID userId, UUID farmId, CreateFieldRequest request) {
        Farm farm = farmService.requireOwnedFarm(userId, farmId);
        if (request.usableArea().compareTo(request.totalArea()) > 0) {
            throw new BadRequestException("field.usable_area_exceeded",
                    "Usable area cannot exceed total field area");
        }

        Field field = new Field();
        field.setFarm(farm);
        field.setName(request.name().trim());
        field.setTotalArea(request.totalArea());
        field.setUsableArea(request.usableArea());
        field.setAreaUnit(request.areaUnit());
        field.setTotalAreaAcres(AreaUnitConverter.toAcres(request.totalArea(), request.areaUnit()));
        field.setUsableAreaAcres(AreaUnitConverter.toAcres(request.usableArea(), request.areaUnit()));
        field.setSoilType(resolveSoilType(request.soilTypeId()));
        field.setIrrigationType(resolveIrrigationType(request.irrigationTypeId()));
        field.setSurveySubdivision(request.surveySubdivision());
        field.setNotes(request.notes());
        field.setActive(true);

        Field saved = fieldRepository.save(field);
        auditService.record(userId, "ROLE_FARMER", "FIELD_CREATED", "fields", saved.getId(),
                Map.of("farmId", farmId.toString(), "usableAcres", saved.getUsableAreaAcres().toPlainString()));
        return fieldMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FieldResponse> listFieldsForFarm(UUID userId, UUID farmId) {
        farmService.requireOwnedFarm(userId, farmId);
        return fieldRepository.findByFarmIdAndDeletedAtIsNullOrderByCreatedAtDesc(farmId).stream()
                .map(fieldMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FieldResponse getField(UUID userId, UUID fieldId) {
        return fieldMapper.toResponse(requireOwnedField(userId, fieldId));
    }

    @Transactional
    public FieldResponse updateField(UUID userId, UUID fieldId, UpdateFieldRequest request) {
        Field field = requireOwnedField(userId, fieldId);
        if (request.name() != null && !request.name().isBlank()) {
            field.setName(request.name().trim());
        }
        AreaUnit unit = request.areaUnit() != null ? request.areaUnit() : field.getAreaUnit();
        BigDecimal total = request.totalArea() != null ? request.totalArea() : field.getTotalArea();
        BigDecimal usable = request.usableArea() != null ? request.usableArea() : field.getUsableArea();
        if (usable.compareTo(total) > 0) {
            throw new BadRequestException("field.usable_area_exceeded",
                    "Usable area cannot exceed total field area");
        }
        field.setAreaUnit(unit);
        field.setTotalArea(total);
        field.setUsableArea(usable);
        field.setTotalAreaAcres(AreaUnitConverter.toAcres(total, unit));
        field.setUsableAreaAcres(AreaUnitConverter.toAcres(usable, unit));

        if (request.soilTypeId() != null) {
            field.setSoilType(resolveSoilType(request.soilTypeId()));
        }
        if (request.irrigationTypeId() != null) {
            field.setIrrigationType(resolveIrrigationType(request.irrigationTypeId()));
        }
        if (request.surveySubdivision() != null) {
            field.setSurveySubdivision(request.surveySubdivision());
        }
        if (request.notes() != null) {
            field.setNotes(request.notes());
        }
        return fieldMapper.toResponse(fieldRepository.save(field));
    }

    @Transactional(readOnly = true)
    public Field requireOwnedField(UUID userId, UUID fieldId) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        Field field = fieldRepository.findByIdAndDeletedAtIsNull(fieldId)
                .orElseThrow(() -> new ResourceNotFoundException("field.not_found", "Field not found"));
        if (!field.getFarm().getFarmer().getId().equals(farmer.getId())) {
            throw new ForbiddenException("resource.forbidden", "You do not have permission to access this field");
        }
        return field;
    }

    @Transactional
    public Field requireOwnedFieldForUpdate(UUID userId, UUID fieldId) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        Field field = fieldRepository.findByIdForUpdate(fieldId)
                .orElseThrow(() -> new ResourceNotFoundException("field.not_found", "Field not found"));
        if (!field.getFarm().getFarmer().getId().equals(farmer.getId())) {
            throw new ForbiddenException("resource.forbidden", "You do not have permission to access this field");
        }
        return field;
    }

    private SoilType resolveSoilType(UUID id) {
        if (id == null) return null;
        return soilTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SOIL_TYPE_NOT_FOUND", "Soil type not found"));
    }

    private IrrigationType resolveIrrigationType(UUID id) {
        if (id == null) return null;
        return irrigationTypeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("IRRIGATION_TYPE_NOT_FOUND", "Irrigation type not found"));
    }
}
