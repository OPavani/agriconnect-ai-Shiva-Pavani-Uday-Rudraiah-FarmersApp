package com.agriconnect.cropstage.entity;

import com.agriconnect.cultivation.entity.FieldCrop;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "field_crop_stage_history")
public class FieldCropStageHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "field_crop_id", nullable = false)
    private FieldCrop fieldCrop;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private CropStage stage;

    @Column(name = "observed_date", nullable = false)
    private LocalDate observedDate;

    @Column(name = "notes")
    private String notes;

    @Column(name = "recorded_by")
    private UUID recordedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public UUID getId() { return id; }
    public FieldCrop getFieldCrop() { return fieldCrop; }
    public void setFieldCrop(FieldCrop fieldCrop) { this.fieldCrop = fieldCrop; }
    public CropStage getStage() { return stage; }
    public void setStage(CropStage stage) { this.stage = stage; }
    public LocalDate getObservedDate() { return observedDate; }
    public void setObservedDate(LocalDate observedDate) { this.observedDate = observedDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public UUID getRecordedBy() { return recordedBy; }
    public void setRecordedBy(UUID recordedBy) { this.recordedBy = recordedBy; }
    public Instant getCreatedAt() { return createdAt; }
}
