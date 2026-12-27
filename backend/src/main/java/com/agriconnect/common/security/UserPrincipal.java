package com.agriconnect.common.security;

import java.util.Set;
import java.util.UUID;

public record UserPrincipal(
        UUID userId,
        String phoneNumber,
        Set<String> roles
) {
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    public boolean isAdmin() {
        return hasRole("ROLE_ADMIN");
    }
}
