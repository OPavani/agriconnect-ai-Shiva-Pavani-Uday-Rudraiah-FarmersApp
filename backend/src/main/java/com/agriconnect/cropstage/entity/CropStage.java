package com.agriconnect.cropstage.entity;

import com.agriconnect.crop.entity.Crop;
import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "crop_stages")
public class CropStage {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "crop_id", nullable = false)
    private Crop crop;

    @Column(name = "code", nullable = false, length = 60)
    private String code;

    @Column(name = "name_en", nullable = false, length = 120)
    private String nameEn;

    @Column(name = "name_te", nullable = false, length = 160)
    private String nameTe;

    @Column(name = "sequence_order", nullable = false)
    private int sequenceOrder;

    @Column(name = "typical_day_from")
    private Integer typicalDayFrom;

    @Column(name = "typical_day_to")
    private Integer typicalDayTo;

    @Column(name = "description_en")
    private String descriptionEn;

    @Column(name = "description_te")
    private String descriptionTe;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

    public UUID getId() { return id; }
    public Crop getCrop() { return crop; }
    public String getCode() { return code; }
    public String getNameEn() { return nameEn; }
    public String getNameTe() { return nameTe; }
    public int getSequenceOrder() { return sequenceOrder; }
    public Integer getTypicalDayFrom() { return typicalDayFrom; }
    public Integer getTypicalDayTo() { return typicalDayTo; }
    public String getDescriptionEn() { return descriptionEn; }
    public String getDescriptionTe() { return descriptionTe; }
    public boolean isActive() { return active; }
}
