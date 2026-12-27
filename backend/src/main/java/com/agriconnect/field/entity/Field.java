package com.agriconnect.field.entity;

import com.agriconnect.common.entity.BaseAuditableEntity;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.farm.entity.Farm;
import com.agriconnect.farm.entity.IrrigationType;
import com.agriconnect.farm.entity.SoilType;
import jakarta.persistence.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "fields")
@EntityListeners(AuditingEntityListener.class)
public class Field extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "farm_id", nullable = false)
    private Farm farm;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "total_area", nullable = false, precision = 10, scale = 4)
    private BigDecimal totalArea;

    @Column(name = "usable_area", nullable = false, precision = 10, scale = 4)
    private BigDecimal usableArea;

    @Enumerated(EnumType.STRING)
    @Column(name = "area_unit", nullable = false, length = 20)
    private AreaUnit areaUnit = AreaUnit.ACRE;

    @Column(name = "total_area_acres", nullable = false, precision = 10, scale = 4)
    private BigDecimal totalAreaAcres;

    @Column(name = "usable_area_acres", nullable = false, precision = 10, scale = 4)
    private BigDecimal usableAreaAcres;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "soil_type_id")
    private SoilType soilType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "irrigation_type_id")
    private IrrigationType irrigationType;

    @Column(name = "survey_subdivision", length = 80)
    private String surveySubdivision;

    @Column(name = "notes")
    private String notes;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public UUID getId() { return id; }
    public Farm getFarm() { return farm; }
    public void setFarm(Farm farm) { this.farm = farm; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BigDecimal getTotalArea() { return totalArea; }
    public void setTotalArea(BigDecimal totalArea) { this.totalArea = totalArea; }
    public BigDecimal getUsableArea() { return usableArea; }
    public void setUsableArea(BigDecimal usableArea) { this.usableArea = usableArea; }
    public AreaUnit getAreaUnit() { return areaUnit; }
    public void setAreaUnit(AreaUnit areaUnit) { this.areaUnit = areaUnit; }
    public BigDecimal getTotalAreaAcres() { return totalAreaAcres; }
    public void setTotalAreaAcres(BigDecimal totalAreaAcres) { this.totalAreaAcres = totalAreaAcres; }
    public BigDecimal getUsableAreaAcres() { return usableAreaAcres; }
    public void setUsableAreaAcres(BigDecimal usableAreaAcres) { this.usableAreaAcres = usableAreaAcres; }
    public SoilType getSoilType() { return soilType; }
    public void setSoilType(SoilType soilType) { this.soilType = soilType; }
    public IrrigationType getIrrigationType() { return irrigationType; }
    public void setIrrigationType(IrrigationType irrigationType) { this.irrigationType = irrigationType; }
    public String getSurveySubdivision() { return surveySubdivision; }
    public void setSurveySubdivision(String surveySubdivision) { this.surveySubdivision = surveySubdivision; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }
}
