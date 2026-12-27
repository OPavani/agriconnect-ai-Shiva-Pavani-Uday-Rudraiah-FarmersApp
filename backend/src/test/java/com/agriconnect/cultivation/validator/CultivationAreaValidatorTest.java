package com.agriconnect.cultivation.validator;

import com.agriconnect.common.exception.BadRequestException;
import com.agriconnect.cultivation.entity.CultivationStatus;
import com.agriconnect.cultivation.repository.FieldCropRepository;
import com.agriconnect.field.entity.Field;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CultivationAreaValidatorTest {

    @Mock
    private FieldCropRepository fieldCropRepository;

    private CultivationAreaValidator validator;
    private Field field;
    private UUID fieldId;

    @BeforeEach
    void setUp() throws Exception {
        validator = new CultivationAreaValidator(fieldCropRepository);
        fieldId = UUID.randomUUID();
        field = new Field();
        field.setUsableAreaAcres(new BigDecimal("3.0000"));
        java.lang.reflect.Field idField = Field.class.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(field, fieldId);
    }

    @Test
    void allowsPaddy2AcresAndGroundnut1AcreOn3AcreField() {
        when(fieldCropRepository.sumAllocatedAcres(eq(fieldId), anyCollection(), eq(null)))
                .thenReturn(new BigDecimal("2.0000"));

        assertDoesNotThrow(() -> validator.validateAllocation(
                field, new BigDecimal("1.0000"), CultivationStatus.ACTIVE, null));
    }

    @Test
    void rejectsAllocationExceedingUsableFieldArea() {
        when(fieldCropRepository.sumAllocatedAcres(eq(fieldId), anyCollection(), eq(null)))
                .thenReturn(new BigDecimal("2.0000"));

        BadRequestException ex = assertThrows(BadRequestException.class, () -> validator.validateAllocation(
                field, new BigDecimal("1.5000"), CultivationStatus.ACTIVE, null));
        assertEquals("cultivation.area_exceeded", ex.getCode());
    }

    @Test
    void allowsHarvestedRecordRegardlessOfAllocatedArea() {
        assertDoesNotThrow(() -> validator.validateAllocation(
                field, new BigDecimal("5.0000"), CultivationStatus.HARVESTED, null));
    }

    @Test
    void excludesSelfWhenUpdatingExistingCultivation() {
        UUID existingId = UUID.randomUUID();
        when(fieldCropRepository.sumAllocatedAcres(eq(fieldId), anyCollection(), eq(existingId)))
                .thenReturn(new BigDecimal("1.0000"));

        assertDoesNotThrow(() -> validator.validateAllocation(
                field, new BigDecimal("2.0000"), CultivationStatus.ACTIVE, existingId));
    }
}
