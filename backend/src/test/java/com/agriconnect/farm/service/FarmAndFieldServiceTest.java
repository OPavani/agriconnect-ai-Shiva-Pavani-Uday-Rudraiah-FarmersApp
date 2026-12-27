package com.agriconnect.farm.service;

import com.agriconnect.common.audit.AuditService;
import com.agriconnect.common.exception.BadRequestException;
import com.agriconnect.common.exception.ForbiddenException;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.farm.entity.Farm;
import com.agriconnect.farm.repository.FarmRepository;
import com.agriconnect.farm.repository.IrrigationTypeRepository;
import com.agriconnect.farm.repository.SoilTypeRepository;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.farmer.service.FarmerService;
import com.agriconnect.field.dto.CreateFieldRequest;
import com.agriconnect.field.mapper.FieldMapper;
import com.agriconnect.field.repository.FieldRepository;
import com.agriconnect.field.service.FieldService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FarmAndFieldServiceTest {

    @Mock private FarmRepository farmRepository;
    @Mock private SoilTypeRepository soilTypeRepository;
    @Mock private IrrigationTypeRepository irrigationTypeRepository;
    @Mock private FarmerService farmerService;
    @Mock private FieldRepository fieldRepository;
    @Mock private FarmService mockedFarmService;
    @Mock private AuditService auditService;

    @Test
    void rejectsAccessToAnotherFarmersFarm() throws Exception {
        FarmService farmService = new FarmService(farmRepository, soilTypeRepository,
                irrigationTypeRepository, farmerService, null, null, auditService);

        UUID requesterUserId = UUID.randomUUID();
        UUID farmId = UUID.randomUUID();

        FarmerProfile requester = new FarmerProfile();
        setId(requester, UUID.randomUUID());

        FarmerProfile owner = new FarmerProfile();
        setId(owner, UUID.randomUUID());

        Farm farm = new Farm();
        farm.setFarmer(owner);

        when(farmerService.requireByUserId(requesterUserId)).thenReturn(requester);
        when(farmRepository.findByIdAndDeletedAtIsNull(farmId)).thenReturn(Optional.of(farm));

        assertThrows(ForbiddenException.class, () -> farmService.requireOwnedFarm(requesterUserId, farmId));
    }

    @Test
    void rejectsFieldWhenUsableAreaExceedsTotalArea() {
        FieldService fieldService = new FieldService(fieldRepository, mockedFarmService,
                farmerService, soilTypeRepository, irrigationTypeRepository, new FieldMapper(), auditService);

        UUID userId = UUID.randomUUID();
        UUID farmId = UUID.randomUUID();
        when(mockedFarmService.requireOwnedFarm(userId, farmId)).thenReturn(new Farm());

        CreateFieldRequest request = new CreateFieldRequest(
                "Field A1",
                new BigDecimal("3.0"),
                new BigDecimal("3.5"),
                AreaUnit.ACRE,
                null, null, null, null
        );

        BadRequestException ex = assertThrows(BadRequestException.class,
                () -> fieldService.createField(userId, farmId, request));
        assertEquals("field.usable_area_exceeded", ex.getCode());
    }

    private void setId(Object entity, UUID id) throws Exception {
        java.lang.reflect.Field f = entity.getClass().getDeclaredField("id");
        f.setAccessible(true);
        f.set(entity, id);
    }
}
