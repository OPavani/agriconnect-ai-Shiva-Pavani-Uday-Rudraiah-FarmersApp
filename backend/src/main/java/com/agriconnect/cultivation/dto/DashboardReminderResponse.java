package com.agriconnect.cultivation.dto;

import java.time.LocalDate;
import java.util.UUID;

public record DashboardReminderResponse(
        UUID fieldCropId,
        String cropNameEn,
        String cropNameTe,
        String reminderType,
        String messageEn,
        String messageTe,
        LocalDate dueDate
) {
}
