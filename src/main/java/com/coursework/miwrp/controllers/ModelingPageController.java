package com.coursework.miwrp.controllers;
import com.coursework.miwrp.DTO.EnterpriseInputDTO;
import com.coursework.miwrp.Services.NeuralNetworkService;
import com.coursework.miwrp.models.*;
import com.coursework.miwrp.neuralNetwork.FeatureMapper;
import com.coursework.miwrp.repositories.EnterpriseDataRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Controller
public class ModelingPageController {

    private final NeuralNetworkService nnService;

    public ModelingPageController(NeuralNetworkService nnService) {
        this.nnService = nnService;
    }

    @Autowired
    private EnterpriseDataRepository enterpriseRepository;

    @GetMapping("/modeling")
    public String showModelingPage(Model model) {
        // якщо атрибут ще не переданий (наприклад після redirect), створюємо новий
        if (!model.containsAttribute("enterpriseDTO")) {
            model.addAttribute("enterpriseDTO", new EnterpriseInputDTO());
        }
        model.addAttribute("activeTab", "input");
        return "modeling"; // або "pages-html/modeling", якщо файл лежить у підпапці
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
    public String submitModeling(@ModelAttribute("enterpriseDTO") EnterpriseInputDTO dto,
                                 Model model) {

        // 1) DTO -> Entity
        EnterpriseData enterprise = mapDtoToEntity(dto);

        // 2) Фічі для нейронки
        float[] input = FeatureMapper.toInputVector(enterprise);

        // 3) Виклик NN
        String method = enterprise.getRecyclingProcess() != null &&
                enterprise.getRecyclingProcess().getMethod() != null
                ? enterprise.getRecyclingProcess().getMethod()
                : "unknown_method";

        Results results = nnService.predict(input, enterprise);

        // 4) Виводимо на Results-tab
        model.addAttribute("results", results);
        model.addAttribute("enterpriseDTO", dto);
        model.addAttribute("activeTab", "results");

        return "modeling";
    }


    @PostMapping("/save-modeling")
    public String handleFormSave(@ModelAttribute("enterpriseDTO") EnterpriseInputDTO dto,
                                 Model model) {

        // 1) DTO -> Entity
        EnterpriseData enterprise = mapDtoToEntity(dto);

        // 2) NN-передбачення (та сама мережа!)
        float[] input = FeatureMapper.toInputVector(enterprise);

        String method = enterprise.getRecyclingProcess() != null &&
                enterprise.getRecyclingProcess().getMethod() != null
                ? enterprise.getRecyclingProcess().getMethod()
                : "unknown_method";

        Results results = nnService.predict(input, enterprise);
        enterprise.setResults(results);

        // 3) Зберігаємо в БД
        enterpriseRepository.save(enterprise);

        // 4) Повертаємося на Results-tab з прапорцем "saved"
        model.addAttribute("saved", true);
        model.addAttribute("enterpriseDTO", dto);
        model.addAttribute("results", results);
        model.addAttribute("activeTab", "results");

        return "modeling";
    }

    private EnterpriseData mapDtoToEntity(EnterpriseInputDTO dto) {
        EnterpriseData enterprise = new EnterpriseData();
        enterprise.setType(dto.getType());
        enterprise.setAnnualOutput(dto.getAnnualOutput());
        enterprise.setSeasonality(dto.getSeasonality());

        // Waste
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

        // Recycling
        RecyclingProcess process = new RecyclingProcess();
        process.setMethod(dto.getMethod());
        process.setEfficiency(dto.getEfficiency());
        process.setEnergyConsumption(dto.getEnergyConsumption());
        process.setCo2Emission(dto.getCo2Emission());
        process.setCost(dto.getCost());
        process.setProcessTime(dto.getProcessTime());
        process.setEnterprise(enterprise);
        enterprise.setRecyclingProcess(process);

        // Env
        EnvironmentalParameters env = new EnvironmentalParameters();
        env.setStorageTemperature(dto.getStorageTemperature());
        env.setEnvironmentHumidity(dto.getEnvironmentHumidity());
        env.setExpectedGrowth(dto.getExpectedGrowth());
        env.setEnterprise(enterprise);
        enterprise.setEnvironmentalParameters(env);

        return enterprise;
    }


}
