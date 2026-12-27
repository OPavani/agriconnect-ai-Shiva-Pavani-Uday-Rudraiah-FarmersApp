package com.agriconnect.cultivation.entity;

public enum CultivationStatus {
    PLANNED,
    ACTIVE,
    HARVESTED,
    FAILED,
    CANCELLED;

    public boolean occupiesFieldArea() {
        return this == PLANNED || this == ACTIVE;
    }
}
