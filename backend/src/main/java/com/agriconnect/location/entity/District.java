package com.agriconnect.location.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "districts")
public class District {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "state_code", nullable = false, length = 10)
    private String stateCode;

    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "name_en", nullable = false, length = 120)
    private String nameEn;

    @Column(name = "name_te", nullable = false, length = 160)
    private String nameTe;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public UUID getId() { return id; }
    public String getStateCode() { return stateCode; }
    public String getCode() { return code; }
    public String getNameEn() { return nameEn; }
    public String getNameTe() { return nameTe; }
    public boolean isActive() { return active; }
}
