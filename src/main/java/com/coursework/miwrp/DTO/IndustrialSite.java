package com.coursework.miwrp.DTO;

public class IndustrialSite {
    private Long id;
    private String name;
    private String city;
    private double latitude;
    private double longitude;
    private String type;           // metallurgy / chemical / energy / recycling
    private String impactLevel;    // low / medium / high
    private long annualWasteTons;  // Відходи/рік, т
    private long annualCo2Tons;    // CO2/рік, т
    private int toxicityIndex;
    private long energyConsumptionMWh;   // МВт·год/рік
    private String recyclingPotential;
    private int airPollutionIndex;

    public IndustrialSite() {
    }

    public IndustrialSite(Long id, String name, String city, double latitude, double longitude, String type, String impactLevel, long annualWasteTons, long annualCo2Tons, String recyclingPotential, int toxicityIndex, long energyConsumptionMWh, int airPollutionIndex) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.latitude = latitude;
        this.longitude = longitude;
        this.type = type;
        this.impactLevel = impactLevel;
        this.annualWasteTons = annualWasteTons;
        this.annualCo2Tons = annualCo2Tons;
        this.recyclingPotential = recyclingPotential;
        this.airPollutionIndex = airPollutionIndex;
        this.energyConsumptionMWh = energyConsumptionMWh;
        this.toxicityIndex = toxicityIndex;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getImpactLevel() {
        return impactLevel;
    }

    public void setImpactLevel(String impactLevel) {
        this.impactLevel = impactLevel;
    }

    public long getAnnualWasteTons() {
        return annualWasteTons;
    }

    public void setAnnualWasteTons(long annualWasteTons) {
        this.annualWasteTons = annualWasteTons;
    }

    public long getAnnualCo2Tons() {
        return annualCo2Tons;
    }

    public void setAnnualCo2Tons(long annualCo2Tons) {
        this.annualCo2Tons = annualCo2Tons;
    }

    public String getRecyclingPotential() {
        return recyclingPotential;
    }

    public void setRecyclingPotential(String recyclingPotential) {
        this.recyclingPotential = recyclingPotential;
    }

    public int getAirPollutionIndex() {
        return airPollutionIndex;
    }

    public void setAirPollutionIndex(int airPollutionIndex) {
        this.airPollutionIndex = airPollutionIndex;
    }

    public int getToxicityIndex() {
        return toxicityIndex;
    }

    public void setToxicityIndex(int toxicityIndex) {
        this.toxicityIndex = toxicityIndex;
    }

    public long getEnergyConsumptionMWh() {
        return energyConsumptionMWh;
    }

    public void setEnergyConsumptionMWh(long energyConsumptionMWh) {
        this.energyConsumptionMWh = energyConsumptionMWh;
    }

}

