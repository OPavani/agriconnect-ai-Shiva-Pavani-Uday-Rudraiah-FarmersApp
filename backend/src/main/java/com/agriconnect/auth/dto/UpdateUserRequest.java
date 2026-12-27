package com.agriconnect.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(
        @Size(min = 2, max = 150, message = "Full name must be between 2 and 150 characters")
        String fullName,

        @Email(message = "Invalid email format")
        @Size(max = 180)
        String email,

        @Pattern(regexp = "^(te|en)$", message = "Language must be 'te' or 'en'")
        String preferredLanguage
) {
}
