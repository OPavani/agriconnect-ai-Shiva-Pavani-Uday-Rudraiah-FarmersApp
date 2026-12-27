package com.agriconnect.fertilizerhistory.entity;

import com.agriconnect.common.entity.BaseAuditableEntity;
import com.agriconnect.cultivation.entity.FieldCrop;
import jakarta.persistence.*;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "treatment_history")
@EntityListeners(AuditingEntityListener.class)
public class TreatmentHistory extends BaseAuditableEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "field_crop_id", nullable = false)
    private FieldCrop fieldCrop;

    @Column(name = "treatment_type", nullable = false, length = 60)
    private String treatmentType;

    @Column(name = "product_name", nullable = false, length = 160)
    private String productName;

    @Column(name = "target_issue", length = 200)
    private String targetIssue;

    @Column(name = "quantity", precision = 10, scale = 3)
    private BigDecimal quantity;

    @Column(name = "quantity_unit", length = 30)
    private String quantityUnit;

    @Column(name = "application_method", length = 60)
    private String applicationMethod;

    @Column(name = "treatment_date", nullable = false)
    private LocalDate treatmentDate;

    @Column(name = "outcome_notes")
    private String outcomeNotes;

    @Column(name = "recorded_by")
    private UUID recordedBy;

    public UUID getId() { return id; }
    public FieldCrop getFieldCrop() { return fieldCrop; }
    public void setFieldCrop(FieldCrop fieldCrop) { this.fieldCrop = fieldCrop; }
    public String getTreatmentType() { return treatmentType; }
    public void setTreatmentType(String treatmentType) { this.treatmentType = treatmentType; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getTargetIssue() { return targetIssue; }
    public void setTargetIssue(String targetIssue) { this.targetIssue = targetIssue; }
    public BigDecimal getQuantity() { return quantity; }
    public void setQuantity(BigDecimal quantity) { this.quantity = quantity; }
    public String getQuantityUnit() { return quantityUnit; }
    public void setQuantityUnit(String quantityUnit) { this.quantityUnit = quantityUnit; }
    public String getApplicationMethod() { return applicationMethod; }
    public void setApplicationMethod(String applicationMethod) { this.applicationMethod = applicationMethod; }
    public LocalDate getTreatmentDate() { return treatmentDate; }
    public void setTreatmentDate(LocalDate treatmentDate) { this.treatmentDate = treatmentDate; }
    public String getOutcomeNotes() { return outcomeNotes; }
    public void setOutcomeNotes(String outcomeNotes) { this.outcomeNotes = outcomeNotes; }
    public UUID getRecordedBy() { return recordedBy; }
    public void setRecordedBy(UUID recordedBy) { this.recordedBy = recordedBy; }
}
