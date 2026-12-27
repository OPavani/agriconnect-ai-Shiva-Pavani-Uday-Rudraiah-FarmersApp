package com.agriconnect.location.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "villages")
public class Village {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "mandal_id", nullable = false)
    private Mandal mandal;

    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    @Column(name = "name_en", nullable = false, length = 120)
    private String nameEn;

    @Column(name = "name_te", nullable = false, length = 160)
    private String nameTe;

    @Column(name = "pincode", length = 10)
    private String pincode;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public UUID getId() { return id; }
    public Mandal getMandal() { return mandal; }
    public String getCode() { return code; }
    public String getNameEn() { return nameEn; }
    public String getNameTe() { return nameTe; }
    public String getPincode() { return pincode; }
    public boolean isActive() { return active; }
}
