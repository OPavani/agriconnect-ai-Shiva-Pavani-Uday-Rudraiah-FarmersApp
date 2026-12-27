package com.agriconnect.crop.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "crop_varieties")
public class CropVariety {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;

    @Column(name = "code", nullable = false, unique = true, length = 60)
    private String code;

    @Column(name = "name_en", nullable = false, length = 150)
    private String nameEn;

    @Column(name = "name_te", nullable = false, length = 180)
    private String nameTe;

    @Column(name = "duration_days")
    private Integer durationDays;

    @Column(name = "is_sample_data", nullable = false)
    private boolean sampleData = true;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public UUID getId() { return id; }
    public Crop getCrop() { return crop; }
    public String getCode() { return code; }
    public String getNameEn() { return nameEn; }
    public String getNameTe() { return nameTe; }
    public Integer getDurationDays() { return durationDays; }
    public boolean isSampleData() { return sampleData; }
    public boolean isActive() { return active; }
}
