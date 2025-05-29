package com.coursework.miwrp.controllers;
import com.coursework.miwrp.DTO.EnterpriseInputDTO;
import com.coursework.miwrp.models.*;
import com.coursework.miwrp.neuralNetwork.SimpleNeuralNetwork;
import com.coursework.miwrp.repositories.EnterpriseDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ModelingPageController {

    @Autowired
    private EnterpriseDataRepository enterpriseRepository;

    @GetMapping("/modeling")
    public String modeling(Model model) {
        model.addAttribute("enterpriseDTO", new EnterpriseInputDTO());
        return "modeling";
    }

    @RestController
    @RequestMapping("/api/enterprises")
    public class EnterpriseApiController {

        @Autowired
        private EnterpriseDataRepository repository;

        @GetMapping
        public List<EnterpriseInputDTO> getAll() {
            return repository.findAll().stream()
                    .map(EnterpriseInputDTO::fromEntity)
                    .collect(Collectors.toList());
        }

        @GetMapping("/{id}")
        public EnterpriseInputDTO getOne(@PathVariable Long id) {
            EnterpriseData ent = repository.findById(id).orElseThrow();
            return EnterpriseInputDTO.fromEntity(ent); // трансформуй в DTO
        }
    }

    @PostMapping("/submit-modeling")
    public String handleFormCalculate(@ModelAttribute EnterpriseInputDTO dto, Model model) {
        // Побудова моделі, але без збереження в БД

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

        // Нейромережа — обрахунок без збереження
        SimpleNeuralNetwork nn = new SimpleNeuralNetwork();
        float[] input = {
                dto.getAnnualOutput(),
                "Permanent".equalsIgnoreCase(dto.getSeasonality()) ? 1 : 0,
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
        enterprise.setResults(results); // тільки щоб вивести графік, не для БД

        // Повертаємо дані назад у шаблон
        model.addAttribute("enterpriseDTO", dto);     // Повертаємо заповнену форму
        model.addAttribute("results", results);       // Показуємо обрахунки
        model.addAttribute("activeTab", "results");   // Переключаємось на табу "Результати"

        return "modeling"; // Повернення на ту ж саму сторінку
    }


    @PostMapping("/save-modeling")
    public String handleFormSave(@ModelAttribute EnterpriseInputDTO dto, Model model) {
        EnterpriseData enterprise = new EnterpriseData();

        // Повна побудова моделі:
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

        // Нейромережа (можеш також дублювати тут якщо треба перед збереженням)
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

        // ⬇️ ЗБЕРЕЖЕННЯ В БАЗУ
        enterpriseRepository.save(enterprise);

        model.addAttribute("saved", true); // можна показати повідомлення
        model.addAttribute("enterpriseDTO", dto);
        model.addAttribute("results", results);
        model.addAttribute("activeTab", "results");

        return "modeling";
    }

}
