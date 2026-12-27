package com.agriconnect.cultivation.validator;

import com.agriconnect.common.exception.BadRequestException;
import com.agriconnect.cultivation.entity.CultivationStatus;
import com.agriconnect.cultivation.repository.FieldCropRepository;
import com.agriconnect.field.entity.Field;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

/**
 * Ensures simultaneous PLANNED/ACTIVE cultivations in a field never exceed the field's usable area.
 */
@Component
public class CultivationAreaValidator {

    private static final List<CultivationStatus> OCCUPYING_STATUSES =
            List.of(CultivationStatus.PLANNED, CultivationStatus.ACTIVE);

    private final FieldCropRepository fieldCropRepository;

    public CultivationAreaValidator(FieldCropRepository fieldCropRepository) {
        this.fieldCropRepository = fieldCropRepository;
    }

    public void validateAllocation(Field field,
                                   BigDecimal requestedAcres,
                                   CultivationStatus targetStatus,
                                   UUID excludeFieldCropId) {
        if (requestedAcres == null || requestedAcres.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("INVALID_AREA", "Cultivated area must be greater than zero");
        }
        if (targetStatus == null || !targetStatus.occupiesFieldArea()) {
            return;
        }
        BigDecimal alreadyAllocated = fieldCropRepository.sumAllocatedAcres(
                field.getId(), OCCUPYING_STATUSES, excludeFieldCropId);
        if (alreadyAllocated == null) {
            alreadyAllocated = BigDecimal.ZERO;
        }
        BigDecimal projectedTotal = alreadyAllocated.add(requestedAcres);
        if (projectedTotal.compareTo(field.getUsableAreaAcres()) > 0) {
            BigDecimal remaining = field.getUsableAreaAcres().subtract(alreadyAllocated).max(BigDecimal.ZERO);
            throw new BadRequestException(
                    "cultivation.area_exceeded",
                    "Requested area (" + requestedAcres + " acres) exceeds remaining usable field area ("
                            + remaining + " acres)"
            );
        }
    }
}
