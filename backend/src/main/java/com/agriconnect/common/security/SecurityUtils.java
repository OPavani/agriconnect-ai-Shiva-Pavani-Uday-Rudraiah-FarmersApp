package com.agriconnect.common.security;

import com.agriconnect.common.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

public final class SecurityUtils {

    private SecurityUtils() {
    }

    public static UserPrincipal currentPrincipal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal principal)) {
            throw new UnauthorizedException("auth.token.invalid", "Authentication required");
        }
        return principal;
    }

    public static UUID currentUserId() {
        return currentPrincipal().userId();
    }

    public static String primaryRole() {
        return currentPrincipal().roles().stream().findFirst().orElse("ROLE_USER");
    }
}
