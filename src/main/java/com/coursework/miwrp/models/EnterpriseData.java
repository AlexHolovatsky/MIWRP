package com.coursework.miwrp.models;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;

@Entity
@Table(name = "enterprise_data")
public class EnterpriseData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String type;

    @Column(name = "annual_output")
    private Float annualOutput;

    private String seasonality;

    @OneToOne(mappedBy = "enterprise", cascade = CascadeType.ALL)
    private WasteData wasteData;

    @OneToOne(mappedBy = "enterprise", cascade = CascadeType.ALL)
    private RecyclingProcess recyclingProcess;

    @OneToOne(mappedBy = "enterprise", cascade = CascadeType.ALL)
    private EnvironmentalParameters environmentalParameters;

    @OneToOne(mappedBy = "enterprise", cascade = CascadeType.ALL)
    @JsonManagedReference
    private Results results;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Float getAnnualOutput() {
        return annualOutput;
    }

    public void setAnnualOutput(Float annualOutput) {
        this.annualOutput = annualOutput;
    }

    public String getSeasonality() {
        return seasonality;
    }

    public void setSeasonality(String seasonality) {
        this.seasonality = seasonality;
    }

    public WasteData getWasteData() {
        return wasteData;
    }

    public void setWasteData(WasteData wasteData) {
        this.wasteData = wasteData;
    }

    public RecyclingProcess getRecyclingProcess() {
        return recyclingProcess;
    }

    public void setRecyclingProcess(RecyclingProcess recyclingProcess) {
        this.recyclingProcess = recyclingProcess;
    }

    public EnvironmentalParameters getEnvironmentalParameters() {
        return environmentalParameters;
    }

    public void setEnvironmentalParameters(EnvironmentalParameters environmentalParameters) {
        this.environmentalParameters = environmentalParameters;
    }

    public Results getResults() {
        return results;
    }

    public void setResults(Results results) {
        this.results = results;
    }
}

