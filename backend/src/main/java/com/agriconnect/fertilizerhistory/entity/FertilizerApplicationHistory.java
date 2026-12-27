package com.agriconnect.fertilizerhistory.entity;

import com.agriconnect.common.entity.BaseAuditableEntity;
import com.agriconnect.cultivation.entity.FieldCrop;
import jakarta.persistence.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Records ACTUAL fertilizer application on a specific crop cultivation (field_crop_id).
 * Completely independent from marketplace orders / purchases.
 */
@Entity
@Table(name = "fertilizer_application_history")
@EntityListeners(AuditingEntityListener.class)
public class FertilizerApplicationHistory extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "field_crop_id", nullable = false)
    private FieldCrop fieldCrop;

    @Column(name = "fertilizer_name", nullable = false, length = 160)
    private String fertilizerName;

    @Column(name = "brand_name", length = 160)
    private String brandName;

    @Column(name = "quantity", nullable = false, precision = 10, scale = 3)
    private BigDecimal quantity;

    @Enumerated(EnumType.STRING)
    @Column(name = "quantity_unit", nullable = false, length = 30)
    private QuantityUnit quantityUnit;

    @Column(name = "application_method", length = 60)
    private String applicationMethod;

    @Column(name = "application_date", nullable = false)
    private LocalDate applicationDate;

    @Column(name = "notes")
    private String notes;

    @Column(name = "recorded_by")
    private UUID recordedBy;

    public UUID getId() { return id; }
    public FieldCrop getFieldCrop() { return fieldCrop; }
    public void setFieldCrop(FieldCrop fieldCrop) { this.fieldCrop = fieldCrop; }
    public String getFertilizerName() { return fertilizerName; }
    public void setFertilizerName(String fertilizerName) { this.fertilizerName = fertilizerName; }
    public String getBrandName() { return brandName; }
    public void setBrandName(String brandName) { this.brandName = brandName; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public QuantityUnit getQuantityUnit() { return quantityUnit; }
    public void setQuantityUnit(QuantityUnit quantityUnit) { this.quantityUnit = quantityUnit; }
    public String getApplicationMethod() { return applicationMethod; }
    public void setApplicationMethod(String applicationMethod) { this.applicationMethod = applicationMethod; }
    public LocalDate getApplicationDate() { return applicationDate; }
    public void setApplicationDate(LocalDate applicationDate) { this.applicationDate = applicationDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public UUID getRecordedBy() { return recordedBy; }
    public void setRecordedBy(UUID recordedBy) { this.recordedBy = recordedBy; }
}
