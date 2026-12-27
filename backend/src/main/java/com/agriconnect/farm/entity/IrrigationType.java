package com.agriconnect.farm.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "irrigation_types")
public class IrrigationType {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 40)
    private String code;

    @Column(name = "name_en", nullable = false, length = 100)
    private String nameEn;

    @Column(name = "name_te", nullable = false, length = 140)
    private String nameTe;

    @Column(name = "description")
    private String description;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getNameEn() { return nameEn; }
    public String getNameTe() { return nameTe; }
    public String getDescription() { return description; }
    public boolean isActive() { return active; }
}
