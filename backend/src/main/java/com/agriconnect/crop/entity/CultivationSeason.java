package com.agriconnect.crop.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "cultivation_seasons")
public class CultivationSeason {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "code", nullable = false, unique = true, length = 30)
    private String code;

    @Column(name = "name_en", nullable = false, length = 80)
    private String nameEn;

    @Column(name = "name_te", nullable = false, length = 120)
    private String nameTe;

    @Column(name = "start_month")
    private Integer startMonth;

    @Column(name = "end_month")
    private Integer endMonth;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getNameEn() { return nameEn; }
    public String getNameTe() { return nameTe; }
    public Integer getStartMonth() { return startMonth; }
    public Integer getEndMonth() { return endMonth; }
    public boolean isActive() { return active; }
}
