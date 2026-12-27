package com.agriconnect.farm.entity;

import com.agriconnect.common.entity.BaseAuditableEntity;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.farmer.entity.FarmerProfile;
import com.agriconnect.location.entity.Location;
import jakarta.persistence.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "farms")
@EntityListeners(AuditingEntityListener.class)
public class Farm extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farmer_id", nullable = false)
    private FarmerProfile farmer;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id")
    private Location location;

    @Column(name = "total_area", nullable = false, precision = 10, scale = 4)
    private BigDecimal totalArea;

    @Enumerated(EnumType.STRING)
    @Column(name = "area_unit", nullable = false, length = 20)
    private AreaUnit areaUnit = AreaUnit.ACRE;

    @Column(name = "total_area_acres", nullable = false, precision = 10, scale = 4)
    private BigDecimal totalAreaAcres;

    @Column(name = "survey_number", length = 80)
    private String surveyNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "ownership_type", nullable = false, length = 40)
    private OwnershipType ownershipType = OwnershipType.OWNED;

    @Column(name = "notes")
    private String notes;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public UUID getId() { return id; }
    public FarmerProfile getFarmer() { return farmer; }
    public void setFarmer(FarmerProfile farmer) { this.farmer = farmer; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }
    public BigDecimal getTotalArea() { return totalArea; }
    public void setTotalArea(BigDecimal totalArea) { this.totalArea = totalArea; }
    public AreaUnit getAreaUnit() { return areaUnit; }
    public void setAreaUnit(AreaUnit areaUnit) { this.areaUnit = areaUnit; }
    public BigDecimal getTotalAreaAcres() { return totalAreaAcres; }
    public void setTotalAreaAcres(BigDecimal totalAreaAcres) { this.totalAreaAcres = totalAreaAcres; }
    public String getSurveyNumber() { return surveyNumber; }
    public void setSurveyNumber(String surveyNumber) { this.surveyNumber = surveyNumber; }
    public OwnershipType getOwnershipType() { return ownershipType; }
    public void setOwnershipType(OwnershipType ownershipType) { this.ownershipType = ownershipType; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }
}
