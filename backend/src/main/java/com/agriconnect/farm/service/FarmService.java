package com.agriconnect.farm.service;

import com.agriconnect.common.audit.AuditService;
import com.agriconnect.common.exception.ForbiddenException;
import com.agriconnect.common.exception.ResourceNotFoundException;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.common.util.AreaUnitConverter;
import com.agriconnect.farm.dto.*;
import com.agriconnect.farm.entity.Farm;
import com.agriconnect.farm.entity.OwnershipType;
import com.agriconnect.farm.mapper.FarmMapper;
import com.agriconnect.farm.repository.FarmRepository;
import com.agriconnect.farm.repository.IrrigationTypeRepository;
import com.agriconnect.farm.repository.SoilTypeRepository;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.farmer.service.FarmerService;
import com.agriconnect.location.entity.Location;
import com.agriconnect.location.service.LocationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class FarmService {

    private final FarmRepository farmRepository;
    private final SoilTypeRepository soilTypeRepository;
    private final IrrigationTypeRepository irrigationTypeRepository;
    private final FarmerService farmerService;
    private final LocationService locationService;
    private final FarmMapper farmMapper;
    private final AuditService auditService;

    public FarmService(FarmRepository farmRepository,
                       SoilTypeRepository soilTypeRepository,
                       IrrigationTypeRepository irrigationTypeRepository,
                       FarmerService farmerService,
                       LocationService locationService,
                       FarmMapper farmMapper,
                       AuditService auditService) {
        this.farmRepository = farmRepository;
        this.soilTypeRepository = soilTypeRepository;
        this.irrigationTypeRepository = irrigationTypeRepository;
        this.farmerService = farmerService;
        this.locationService = locationService;
        this.farmMapper = farmMapper;
        this.auditService = auditService;
    }

    @Transactional(readOnly = true)
    public List<SoilTypeResponse> listSoilTypes() {
        return soilTypeRepository.findByActiveTrueOrderByNameEnAsc().stream()
                .map(s -> new SoilTypeResponse(s.getId(), s.getCode(), s.getNameEn(), s.getNameTe()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<IrrigationTypeResponse> listIrrigationTypes() {
        return irrigationTypeRepository.findByActiveTrueOrderByNameEnAsc().stream()
                .map(i -> new IrrigationTypeResponse(i.getId(), i.getCode(), i.getNameEn(), i.getNameTe()))
                .toList();
    }

    @Transactional
    public FarmResponse createFarm(UUID userId, CreateFarmRequest request) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        Location location = locationService.createOrUpdate(null, request.location());
        BigDecimal acres = AreaUnitConverter.toAcres(request.totalArea(), request.areaUnit());

        Farm farm = new Farm();
        farm.setFarmer(farmer);
        farm.setName(request.name().trim());
        farm.setLocation(location);
        farm.setTotalArea(request.totalArea());
        farm.setAreaUnit(request.areaUnit());
        farm.setTotalAreaAcres(acres);
        farm.setSurveyNumber(request.surveyNumber());
        farm.setOwnershipType(request.ownershipType() != null ? request.ownershipType() : OwnershipType.OWNED);
        farm.setNotes(request.notes());
        farm.setActive(true);

        Farm saved = farmRepository.save(farm);
        auditService.record(userId, "ROLE_FARMER", "FARM_CREATED", "farms", saved.getId(),
                Map.of("name", saved.getName(), "acres", acres.toPlainString()));
        return farmMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<FarmResponse> listMyFarms(UUID userId) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        return farmRepository.findByFarmerIdAndDeletedAtIsNullOrderByCreatedAtDesc(farmer.getId()).stream()
                .map(farmMapper::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public FarmResponse getFarm(UUID userId, UUID farmId) {
        return farmMapper.toResponse(requireOwnedFarm(userId, farmId));
    }

    @Transactional
    public FarmResponse updateFarm(UUID userId, UUID farmId, UpdateFarmRequest request) {
        Farm farm = requireOwnedFarm(userId, farmId);
        if (request.name() != null && !request.name().isBlank()) {
            farm.setName(request.name().trim());
        }
        AreaUnit unit = request.areaUnit() != null ? request.areaUnit() : farm.getAreaUnit();
        BigDecimal area = request.totalArea() != null ? request.totalArea() : farm.getTotalArea();
        farm.setAreaUnit(unit);
        farm.setTotalArea(area);
        farm.setTotalAreaAcres(AreaUnitConverter.toAcres(area, unit));

        if (request.surveyNumber() != null) {
            farm.setSurveyNumber(request.surveyNumber());
        }
        if (request.ownershipType() != null) {
            farm.setOwnershipType(request.ownershipType());
        }
        if (request.notes() != null) {
            farm.setNotes(request.notes());
        }
        if (request.location() != null) {
            farm.setLocation(locationService.createOrUpdate(farm.getLocation(), request.location()));
        }
        return farmMapper.toResponse(farmRepository.save(farm));
    }

    @Transactional(readOnly = true)
    public Farm requireOwnedFarm(UUID userId, UUID farmId) {
        FarmerProfile farmer = farmerService.requireByUserId(userId);
        Farm farm = farmRepository.findByIdAndDeletedAtIsNull(farmId)
                .orElseThrow(() -> new ResourceNotFoundException("farm.not_found", "Farm not found"));
        if (!farm.getFarmer().getId().equals(farmer.getId())) {
            throw new ForbiddenException("resource.forbidden", "You do not have permission to access this farm");
        }
        return farm;
    }
}
