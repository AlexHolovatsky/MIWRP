package com.coursework.miwrp.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "environmental_parameters")
public class EnvironmentalParameters {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "enterprise_id")
    private EnterpriseData enterprise;

    @Column(name = "storage_temperature")
    private Float storageTemperature;

    @Column(name = "environment_humidity")
    private Float environmentHumidity;

    @Column(name = "expected_growth")
    private Float expectedGrowth;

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

    public Float getStorageTemperature() {
        return storageTemperature;
    }

    public void setStorageTemperature(Float storageTemperature) {
        this.storageTemperature = storageTemperature;
    }

    public Float getEnvironmentHumidity() {
        return environmentHumidity;
    }

    public void setEnvironmentHumidity(Float environmentHumidity) {
        this.environmentHumidity = environmentHumidity;
    }

    public Float getExpectedGrowth() {
        return expectedGrowth;
    }

    public void setExpectedGrowth(Float expectedGrowth) {
        this.expectedGrowth = expectedGrowth;
    }

    // Getters and setters
}
