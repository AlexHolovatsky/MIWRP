package com.coursework.miwrp.models;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "recycling_process")
public class RecyclingProcess {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne
    @JoinColumn(name = "enterprise_id")
    private EnterpriseData enterprise;

    private String method;

    private Float efficiency;

    @Column(name = "energy_consumption")
    private Float energyConsumption;

    @Column(name = "co2_emission")
    private Float co2Emission;

    private Float cost;

    @Column(name = "process_time")
    private Float processTime;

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

    public String getMethod() {
        return method;
    }

    public void setMethod(String method) {
        this.method = method;
    }

    public Float getEfficiency() {
        return efficiency;
    }

    public void setEfficiency(Float efficiency) {
        this.efficiency = efficiency;
    }

    public Float getEnergyConsumption() {
        return energyConsumption;
    }

    public void setEnergyConsumption(Float energyConsumption) {
        this.energyConsumption = energyConsumption;
    }

    public Float getCo2Emission() {
        return co2Emission;
    }

    public void setCo2Emission(Float co2Emission) {
        this.co2Emission = co2Emission;
    }

    public Float getCost() {
        return cost;
    }

    public void setCost(Float cost) {
        this.cost = cost;
    }

    public Float getProcessTime() {
        return processTime;
    }

    public void setProcessTime(Float processTime) {
        this.processTime = processTime;
    }

    // Getters and setters
}
