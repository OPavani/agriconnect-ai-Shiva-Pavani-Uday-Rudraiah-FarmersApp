package com.agriconnect.farm.dto;

import java.util.UUID;

public record IrrigationTypeResponse(UUID id, String code, String nameEn, String nameTe) {
}
