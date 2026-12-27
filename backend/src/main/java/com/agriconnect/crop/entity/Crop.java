package com.agriconnect.crop.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "crops")
public class Crop {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 40)
    private String code;

    @Column(name = "name_en", nullable = false, length = 120)
    private String nameEn;

    @Column(name = "name_te", nullable = false, length = 160)
    private String nameTe;

    @Column(name = "scientific_name", length = 160)
    private String scientificName;

    @Column(name = "category", nullable = false, length = 50)
    private String category;

    @Column(name = "typical_duration_days")
    private Integer typicalDurationDays;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getNameEn() { return nameEn; }
    public String getNameTe() { return nameTe; }
    public String getScientificName() { return scientificName; }
    public String getCategory() { return category; }
    public Integer getTypicalDurationDays() { return typicalDurationDays; }
    public boolean isActive() { return active; }
}
