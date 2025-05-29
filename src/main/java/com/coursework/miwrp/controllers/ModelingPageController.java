package com.coursework.miwrp.controllers;
import com.coursework.miwrp.DTO.EnterpriseInputDTO;
import com.coursework.miwrp.models.*;
import com.coursework.miwrp.neuralNetwork.SimpleNeuralNetwork;
import com.coursework.miwrp.repositories.EnterpriseDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ModelingPageController {

    @Autowired
    private EnterpriseDataRepository enterpriseRepository;

    @GetMapping("/modeling")
    public String modeling(Model model) {
        model.addAttribute("enterpriseDTO", new EnterpriseInputDTO());
        return "modeling";
    }

    @PostMapping("/submit-modeling")
    public String handleFormSubmit(@ModelAttribute EnterpriseInputDTO dto, Model model) {
        // 1. Створення EnterpriseData та вкладених об'єктів
        EnterpriseData enterprise = new EnterpriseData();
        enterprise.setType(dto.getType());
        enterprise.setAnnualOutput(dto.getAnnualOutput());
        enterprise.setSeasonality(dto.getSeasonality());

        WasteData wasteData = new WasteData();
        wasteData.setWasteType(dto.getWasteType());
        wasteData.setWasteAmount(dto.getWasteAmount());
        wasteData.setWasteDensity(dto.getWasteDensity());
        wasteData.setWasteCondition(dto.getWasteCondition());
        wasteData.setToxic(dto.getIsToxic());
        wasteData.setFlammable(dto.getIsFlammable());
        wasteData.setBiodegradable(dto.getIsBiodegradable());
        wasteData.setEnterprise(enterprise);
        enterprise.setWasteData(wasteData);

        RecyclingProcess process = new RecyclingProcess();
        process.setMethod(dto.getMethod());
        process.setEfficiency(dto.getEfficiency());
        process.setEnergyConsumption(dto.getEnergyConsumption());
        process.setCo2Emission(dto.getCo2Emission());
        process.setCost(dto.getCost());
        process.setProcessTime(dto.getProcessTime());
        process.setEnterprise(enterprise);
        enterprise.setRecyclingProcess(process);

        EnvironmentalParameters env = new EnvironmentalParameters();
        env.setStorageTemperature(dto.getStorageTemperature());
        env.setEnvironmentHumidity(dto.getEnvironmentHumidity());
        env.setExpectedGrowth(dto.getExpectedGrowth());
        env.setEnterprise(enterprise);
        enterprise.setEnvironmentalParameters(env);

        // 2. Нейронна мережа
        SimpleNeuralNetwork nn = new SimpleNeuralNetwork();
        float[] input = {
                dto.getAnnualOutput(),
                dto.getSeasonality().equals("Постійна") ? 1 : 0,
                dto.getWasteAmount(),
                dto.getWasteDensity(),
                dto.getIsToxic() ? 1 : 0,
                dto.getIsFlammable() ? 1 : 0,
                dto.getIsBiodegradable() ? 1 : 0,
                dto.getEfficiency(),
                dto.getEnergyConsumption(),
                dto.getCo2Emission(),
                dto.getCost(),
                dto.getProcessTime(),
                dto.getStorageTemperature(),
                dto.getEnvironmentHumidity(),
                dto.getExpectedGrowth()
        };

        Results results = nn.predict(input, enterprise, dto.getMethod());
        enterprise.setResults(results);

        // 3. Зберігаємо все
        enterpriseRepository.save(enterprise);

        model.addAttribute("enterpriseDTO", new EnterpriseInputDTO());
        model.addAttribute("results", results);
        model.addAttribute("activeTab", "results");

        return "modeling"; // без редіректу, щоб передати об'єкт
    }
}
