package com.agriconnect.cultivation.service;

import com.agriconnect.common.audit.AuditService;
import com.agriconnect.common.exception.BadRequestException;
import com.agriconnect.common.exception.ForbiddenException;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.crop.entity.Crop;
import com.agriconnect.crop.repository.CropRepository;
import com.agriconnect.crop.repository.CropVarietyRepository;
import com.agriconnect.crop.repository.CultivationSeasonRepository;
import com.agriconnect.cropactivity.repository.CropActivityHistoryRepository;
import com.agriconnect.cropstage.repository.CropStageRepository;
import com.agriconnect.cropstage.repository.FieldCropStageHistoryRepository;
import com.agriconnect.cultivation.dto.CreateCultivationRequest;
import com.agriconnect.cultivation.entity.CultivationStatus;
import com.agriconnect.cultivation.entity.FieldCrop;
import com.agriconnect.cultivation.mapper.CultivationMapper;
import com.agriconnect.cultivation.repository.FieldCropRepository;
import com.agriconnect.cultivation.validator.CultivationAreaValidator;
import com.agriconnect.farm.entity.Farm;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.farmer.service.FarmerService;
import com.agriconnect.fertilizerhistory.repository.FertilizerApplicationHistoryRepository;
import com.agriconnect.fertilizerhistory.repository.TreatmentHistoryRepository;
import com.agriconnect.field.entity.Field;
import com.agriconnect.field.service.FieldService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CultivationServiceTest {

    @Mock private FieldCropRepository fieldCropRepository;
    @Mock private FieldService fieldService;
    @Mock private FarmerService farmerService;
    @Mock private CropRepository cropRepository;
    @Mock private CropVarietyRepository cropVarietyRepository;
    @Mock private CultivationSeasonRepository seasonRepository;
    @Mock private CropStageRepository cropStageRepository;
    @Mock private FieldCropStageHistoryRepository stageHistoryRepository;
    @Mock private CropActivityHistoryRepository activityHistoryRepository;
    @Mock private FertilizerApplicationHistoryRepository fertilizerHistoryRepository;
    @Mock private TreatmentHistoryRepository treatmentHistoryRepository;
    @Mock private CultivationAreaValidator areaValidator;
    @Mock private AuditService auditService;

    private CultivationService cultivationService;

    @BeforeEach
    void setUp() {
        cultivationService = new CultivationService(
                fieldCropRepository, fieldService, farmerService, cropRepository,
                cropVarietyRepository, seasonRepository, cropStageRepository,
                stageHistoryRepository, activityHistoryRepository, fertilizerHistoryRepository,
                treatmentHistoryRepository, areaValidator, new CultivationMapper(), auditService);
    }

    @Test
    void rejectsHarvestDateBeforeSowingDate() {
        UUID userId = UUID.randomUUID();
        UUID fieldId = UUID.randomUUID();
        when(fieldService.requireOwnedFieldForUpdate(userId, fieldId)).thenReturn(new Field());

        CreateCultivationRequest req = new CreateCultivationRequest(
                UUID.randomUUID(), null, null, 2026, null,
                new BigDecimal("1.5"), AreaUnit.ACRE,
                LocalDate.of(2026, 7, 10),
                LocalDate.of(2026, 6, 1),
                CultivationStatus.ACTIVE,
                null
        );

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> cultivationService.createCultivation(userId, fieldId, req));
        assertEquals("cultivation.invalid_dates", ex.getCode());
    }

    @Test
    void forbidsAccessingAnotherFarmersCropCultivation() throws Exception {
        UUID requesterUserId = UUID.randomUUID();
        UUID fieldCropId = UUID.randomUUID();

        FarmerProfile requester = new FarmerProfile();
        setId(requester, UUID.randomUUID());

        FarmerProfile owner = new FarmerProfile();
        setId(owner, UUID.randomUUID());

        Farm farm = new Farm();
        farm.setFarmer(owner);
        Field field = new Field();
        field.setFarm(farm);
        FieldCrop fc = new FieldCrop();
        fc.setField(field);
        fc.setCrop(new Crop());

        when(farmerService.requireByUserId(requesterUserId)).thenReturn(requester);
        when(fieldCropRepository.findByFieldCropIdAndDeletedAtIsNull(fieldCropId)).thenReturn(Optional.of(fc));

        assertThrows(ForbiddenException.class,
                () -> cultivationService.requireOwnedCultivation(requesterUserId, fieldCropId));
    }

    private void setId(Object entity, UUID id) throws Exception {
        java.lang.reflect.Field f = entity.getClass().getDeclaredField("id");
        f.setAccessible(true);
        f.set(entity, id);
    }
}
