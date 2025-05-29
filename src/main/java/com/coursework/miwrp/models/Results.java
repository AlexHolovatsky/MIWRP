package com.coursework.miwrp.models;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(name = "results")
public class Results {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "enterprise_id")
    @JsonBackReference
    private EnterpriseData enterprise;

    @Column(name = "residual_waste_percentage")
    private Float residualWastePercentage;

    @Column(name = "predicted_co2_emission")
    private Float predictedCo2Emission;

    @Column(name = "predicted_efficiency")
    private Float predictedEfficiency;

    @Column(name = "optimal_method")
    private String optimalMethod;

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

    public Float getResidualWastePercentage() {
        return residualWastePercentage;
    }

    public void setResidualWastePercentage(Float residualWastePercentage) {
        this.residualWastePercentage = residualWastePercentage;
    }

    public Float getPredictedCo2Emission() {
        return predictedCo2Emission;
    }

    public void setPredictedCo2Emission(Float predictedCo2Emission) {
        this.predictedCo2Emission = predictedCo2Emission;
    }

    public Float getPredictedEfficiency() {
        return predictedEfficiency;
    }

    public void setPredictedEfficiency(Float predictedEfficiency) {
        this.predictedEfficiency = predictedEfficiency;
    }

    public String getOptimalMethod() {
        return optimalMethod;
    }

    public void setOptimalMethod(String optimalMethod) {
        this.optimalMethod = optimalMethod;
    }

}
