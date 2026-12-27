package com.agriconnect.cultivation.entity;

import com.agriconnect.common.entity.BaseAuditableEntity;
import com.agriconnect.common.util.AreaUnit;
import com.agriconnect.crop.entity.Crop;
import com.agriconnect.crop.entity.CropVariety;
import com.agriconnect.crop.entity.CultivationSeason;
import com.agriconnect.cropstage.entity.CropStage;
import com.agriconnect.field.entity.Field;
import jakarta.persistence.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Central business entity of AgriConnect AI.
 * Every crop-specific history, consultation, recommendation, and treatment references field_crop_id.
 */
@Entity
@Table(name = "field_crops")
@EntityListeners(AuditingEntityListener.class)
public class FieldCrop extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "field_crop_id")
    private UUID fieldCropId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "field_id", nullable = false)
    private Field field;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "variety_id")
    private CropVariety variety;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "season_id")
    private CultivationSeason season;

    @Column(name = "season_year")
    private Integer seasonYear;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_stage_id")
    private CropStage currentStage;

    @Column(name = "cultivated_area", nullable = false, precision = 10, scale = 4)
    private BigDecimal cultivatedArea;

    @Enumerated(EnumType.STRING)
    @Column(name = "area_unit", nullable = false, length = 20)
    private AreaUnit areaUnit = AreaUnit.ACRE;

    @Column(name = "cultivated_area_acres", nullable = false, precision = 10, scale = 4)
    private BigDecimal cultivatedAreaAcres;

    @Column(name = "sowing_date", nullable = false)
    private LocalDate sowingDate;

    @Column(name = "expected_harvest_date")
    private LocalDate expectedHarvestDate;

    @Column(name = "actual_harvest_date")
    private LocalDate actualHarvestDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private CultivationStatus status = CultivationStatus.ACTIVE;

    @Column(name = "notes")
    private String notes;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    @Column(name = "deleted_at")
    private Instant deletedAt;

    public UUID getFieldCropId() { return fieldCropId; }
    public Field getField() { return field; }
    public void setField(Field field) { this.field = field; }
    public Crop getCrop() { return crop; }
    public void setCrop(Crop crop) { this.crop = crop; }
    public CropVariety getVariety() { return variety; }
    public void setVariety(CropVariety variety) { this.variety = variety; }
    public CultivationSeason getSeason() { return season; }
    public void setSeason(CultivationSeason season) { this.season = season; }
    public Integer getSeasonYear() { return seasonYear; }
    public void setSeasonYear(Integer seasonYear) { this.seasonYear = seasonYear; }
    public CropStage getCurrentStage() { return currentStage; }
    public void setCurrentStage(CropStage currentStage) { this.currentStage = currentStage; }
    public BigDecimal getCultivatedArea() { return cultivatedArea; }
    public void setCultivatedArea(BigDecimal cultivatedArea) { this.cultivatedArea = cultivatedArea; }
    public AreaUnit getAreaUnit() { return areaUnit; }
    public void setAreaUnit(AreaUnit areaUnit) { this.areaUnit = areaUnit; }
    public BigDecimal getCultivatedAreaAcres() { return cultivatedAreaAcres; }
    public void setCultivatedAreaAcres(BigDecimal cultivatedAreaAcres) { this.cultivatedAreaAcres = cultivatedAreaAcres; }
    public LocalDate getSowingDate() { return sowingDate; }
    public void setSowingDate(LocalDate sowingDate) { this.sowingDate = sowingDate; }
    public LocalDate getExpectedHarvestDate() { return expectedHarvestDate; }
    public void setExpectedHarvestDate(LocalDate expectedHarvestDate) { this.expectedHarvestDate = expectedHarvestDate; }
    public LocalDate getActualHarvestDate() { return actualHarvestDate; }
    public void setActualHarvestDate(LocalDate actualHarvestDate) { this.actualHarvestDate = actualHarvestDate; }
    public CultivationStatus getStatus() { return status; }
    public void setStatus(CultivationStatus status) { this.status = status; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getDeletedAt() { return deletedAt; }
    public void setDeletedAt(Instant deletedAt) { this.deletedAt = deletedAt; }
}
