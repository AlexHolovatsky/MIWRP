package com.coursework.miwrp.controllers;

import com.coursework.miwrp.Services.NeuralNetworkService;
import com.coursework.miwrp.models.EnterpriseData;
import com.coursework.miwrp.models.Results;
import com.coursework.miwrp.neuralNetwork.FeatureMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/nn")
public class NeuralNetworkController {
    private final NeuralNetworkService nnService;

    public NeuralNetworkController(NeuralNetworkService nnService) {
        this.nnService = nnService;
    }

    // одноразово (якщо ще не натренована)
    @PostMapping("/train-once")
    public ResponseEntity<String> trainOnce() throws IOException {
        nnService.trainOnSyntheticDataIfNeeded();
        return ResponseEntity.ok("Trained (if not already) and weights saved.");
    }

    // примусове ретренування
    @PostMapping("/retrain")
    public ResponseEntity<String> retrain() throws IOException {
        nnService.retrainOnSyntheticData();
        return ResponseEntity.ok("Retrained on synthetic data and weights saved.");
    }

    @PostMapping("/predict")
    public Results predict(@RequestBody EnterpriseData enterprise) {
        float[] input = FeatureMapper.toInputVector(enterprise);
        String method = enterprise.getRecyclingProcess() != null
                ? enterprise.getRecyclingProcess().getMethod()
                : "unknown_method";

        return nnService.predict(input, enterprise);
    }

}
