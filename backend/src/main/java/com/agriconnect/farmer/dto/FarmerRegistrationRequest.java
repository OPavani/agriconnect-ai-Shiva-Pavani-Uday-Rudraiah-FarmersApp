package com.agriconnect.farmer.dto;

import com.agriconnect.location.dto.LocationRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

public record FarmerRegistrationRequest(
        @NotBlank(message = "Full name is required")
        @Size(min = 2, max = 150)
        String fullName,

        @Pattern(regexp = "^(te|en)$", message = "Preferred language must be 'te' or 'en'")
        String preferredLanguage,

        @Min(0) @Max(80)
        Integer experienceYears,

        @Valid
        LocationRequest location
) {
}
