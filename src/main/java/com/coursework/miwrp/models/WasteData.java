package com.coursework.miwrp.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "waste_data")
public class WasteData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "enterprise_id")
    private EnterpriseData enterprise;

    @Column(name = "waste_type")
    private String wasteType;

    @Column(name = "waste_amount")
    private Float wasteAmount;

    @Column(name = "waste_density")
    private Float wasteDensity;

    @Column(name = "waste_condition")
    private String wasteCondition;

    @Column(name = "is_toxic")
    private Boolean isToxic;

    @Column(name = "is_flammable")
    private Boolean isFlammable;

    @Column(name = "is_biodegradable")
    private Boolean isBiodegradable;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EnterpriseData getEnterprise() {
        return enterprise;
    }

    public void setEnterprise(EnterpriseData enterprise) {
        this.enterprise = enterprise;
    }

    public String getWasteType() {
        return wasteType;
    }

    public void setWasteType(String wasteType) {
        this.wasteType = wasteType;
    }

    public Float getWasteAmount() {
        return wasteAmount;
    }

    public void setWasteAmount(Float wasteAmount) {
        this.wasteAmount = wasteAmount;
    }

    public Float getWasteDensity() {
        return wasteDensity;
    }

    public void setWasteDensity(Float wasteDensity) {
        this.wasteDensity = wasteDensity;
    }

    public String getWasteCondition() {
        return wasteCondition;
    }

    public void setWasteCondition(String wasteCondition) {
        this.wasteCondition = wasteCondition;
    }

    public Boolean getToxic() {
        return isToxic;
    }

    public void setToxic(Boolean toxic) {
        isToxic = toxic;
    }

    public Boolean getFlammable() {
        return isFlammable;
    }

    public void setFlammable(Boolean flammable) {
        isFlammable = flammable;
    }

    public Boolean getBiodegradable() {
        return isBiodegradable;
    }

    public void setBiodegradable(Boolean biodegradable) {
        isBiodegradable = biodegradable;
    }
}

