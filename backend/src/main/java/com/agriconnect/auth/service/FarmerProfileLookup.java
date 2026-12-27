package com.agriconnect.auth.service;

import java.util.UUID;

/**
 * Narrow read-only port so the auth module can report farmer profile completion
 * without introducing circular dependencies with the farmer module.
 */
public interface FarmerProfileLookup {
    boolean hasFarmerProfile(UUID userId);
}
