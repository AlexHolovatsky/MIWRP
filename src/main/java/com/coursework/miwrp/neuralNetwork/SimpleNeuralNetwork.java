package com.coursework.miwrp.neuralNetwork;

import com.coursework.miwrp.models.EnterpriseData;
import com.coursework.miwrp.models.Results;

import java.util.Random;

public class SimpleNeuralNetwork {
    private final int inputSize = 14;
    private final int hiddenSize = 10;
    private final int outputSize = 3;

    private final float[][] weightsInputHidden = new float[hiddenSize][inputSize];
    private final float[][] weightsHiddenOutput = new float[outputSize][hiddenSize];

    public SimpleNeuralNetwork() {
        Random rand = new Random();
        for (int i = 0; i < hiddenSize; i++)
            for (int j = 0; j < inputSize; j++)
                weightsInputHidden[i][j] = rand.nextFloat() - 0.5f;
        for (int i = 0; i < outputSize; i++)
            for (int j = 0; j < hiddenSize; j++)
                weightsHiddenOutput[i][j] = rand.nextFloat() - 0.5f;
    }

    private float sigmoid(float x) {
        return (float) (1 / (1 + Math.exp(-x)));
    }

    private float[] forward(float[] input) {
        float[] hidden = new float[hiddenSize];
        for (int i = 0; i < hiddenSize; i++) {
            float sum = 0;
            for (int j = 0; j < inputSize; j++) {
                sum += weightsInputHidden[i][j] * input[j];
            }
            hidden[i] = sigmoid(sum);
        }

        float[] output = new float[outputSize];
        for (int i = 0; i < outputSize; i++) {
            float sum = 0;
            for (int j = 0; j < hiddenSize; j++) {
                sum += weightsHiddenOutput[i][j] * hidden[j];
            }
            output[i] = sigmoid(sum);  // або лінійно, якщо без нормалізації
        }

        return output;
    }

    public Results predict(float[] input, EnterpriseData enterprise, String method) {
        float[] out = forward(input);

        Results result = new Results();
        result.setEnterprise(enterprise);
        result.setResidualWastePercentage(out[0] * 100); // масштабування
        result.setPredictedCo2Emission(out[1] * 1000);   // масштабування
        result.setPredictedEfficiency(out[2] * 100);
        result.setOptimalMethod(method); // можна замінити логікою, яка визначає метод

        return result;
    }
}


