package com.coursework.miwrp.DTO;

import com.coursework.miwrp.models.EnterpriseData;
import com.coursework.miwrp.models.EnvironmentalParameters;
import com.coursework.miwrp.models.RecyclingProcess;
import com.coursework.miwrp.models.WasteData;

public class EnterpriseInputDTO {
    // Підприємство
    private String type;
    private Float annualOutput;
    private String seasonality;

    // Відходи
    private String wasteType;
    private Float wasteAmount;
    private Float wasteDensity;
    private String wasteCondition;
    private Boolean isToxic;
    private Boolean isFlammable;
    private Boolean isBiodegradable;

    // Рециркуляція
    private String method;
    private Float efficiency;
    private Float energyConsumption;
    private Float co2Emission;
    private Float cost;
    private Float processTime;

    // Екологія
    private Float storageTemperature;
    private Float environmentHumidity;
    private Float expectedGrowth;

    // Геттери і сеттери
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public Float getAnnualOutput() { return annualOutput; }
    public void setAnnualOutput(Float annualOutput) { this.annualOutput = annualOutput; }

    public String getSeasonality() { return seasonality; }
    public void setSeasonality(String seasonality) { this.seasonality = seasonality; }

    public String getWasteType() { return wasteType; }
    public void setWasteType(String wasteType) { this.wasteType = wasteType; }

    public Float getWasteAmount() { return wasteAmount; }
    public void setWasteAmount(Float wasteAmount) { this.wasteAmount = wasteAmount; }

    public Float getWasteDensity() { return wasteDensity; }
    public void setWasteDensity(Float wasteDensity) { this.wasteDensity = wasteDensity; }

    public String getWasteCondition() { return wasteCondition; }
    public void setWasteCondition(String wasteCondition) { this.wasteCondition = wasteCondition; }

    public Boolean getIsToxic() { return isToxic != null && isToxic; }
    public void setIsToxic(Boolean isToxic) { this.isToxic = isToxic; }

    public Boolean getIsFlammable() { return isFlammable != null && isFlammable; }
    public void setIsFlammable(Boolean isFlammable) { this.isFlammable = isFlammable; }

    public Boolean getIsBiodegradable() { return isBiodegradable != null && isBiodegradable; }
    public void setIsBiodegradable(Boolean isBiodegradable) { this.isBiodegradable = isBiodegradable; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }

    public Float getEfficiency() { return efficiency; }
    public void setEfficiency(Float efficiency) { this.efficiency = efficiency; }

    public Float getEnergyConsumption() { return energyConsumption; }
    public void setEnergyConsumption(Float energyConsumption) { this.energyConsumption = energyConsumption; }

    public Float getCo2Emission() { return co2Emission; }
    public void setCo2Emission(Float co2Emission) { this.co2Emission = co2Emission; }

    public Float getCost() { return cost; }
    public void setCost(Float cost) { this.cost = cost; }

    public Float getProcessTime() { return processTime; }
    public void setProcessTime(Float processTime) { this.processTime = processTime; }

    public Float getStorageTemperature() { return storageTemperature; }
    public void setStorageTemperature(Float storageTemperature) { this.storageTemperature = storageTemperature; }

    public Float getEnvironmentHumidity() { return environmentHumidity; }
    public void setEnvironmentHumidity(Float environmentHumidity) { this.environmentHumidity = environmentHumidity; }

    public Float getExpectedGrowth() { return expectedGrowth; }
    public void setExpectedGrowth(Float expectedGrowth) { this.expectedGrowth = expectedGrowth; }

    public static EnterpriseInputDTO fromEntity(EnterpriseData ent) {
        EnterpriseInputDTO dto = new EnterpriseInputDTO();

        // Enterprise
        dto.setType(ent.getType());
        dto.setAnnualOutput(ent.getAnnualOutput());
        dto.setSeasonality(ent.getSeasonality());

        // Waste
        WasteData waste = ent.getWasteData();
        if (waste != null) {
            dto.setWasteType(waste.getWasteType());
            dto.setWasteAmount(waste.getWasteAmount());
            dto.setWasteDensity(waste.getWasteDensity());
            dto.setWasteCondition(waste.getWasteCondition());
            dto.setIsToxic(waste.getToxic());
            dto.setIsFlammable(waste.getFlammable());
            dto.setIsBiodegradable(waste.getBiodegradable());
        }

        // Recycling
        RecyclingProcess process = ent.getRecyclingProcess();
        if (process != null) {
            dto.setMethod(process.getMethod());
            dto.setEfficiency(process.getEfficiency());
            dto.setEnergyConsumption(process.getEnergyConsumption());
            dto.setCo2Emission(process.getCo2Emission());
            dto.setCost(process.getCost());
            dto.setProcessTime(process.getProcessTime());
        }

        // Environment
        EnvironmentalParameters env = ent.getEnvironmentalParameters();
        if (env != null) {
            dto.setStorageTemperature(env.getStorageTemperature());
            dto.setEnvironmentHumidity(env.getEnvironmentHumidity());
            dto.setExpectedGrowth(env.getExpectedGrowth());
        }

        return dto;
    }

}

