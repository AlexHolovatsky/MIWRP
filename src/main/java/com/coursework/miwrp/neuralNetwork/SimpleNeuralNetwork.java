package com.coursework.miwrp.neuralNetwork;

import com.coursework.miwrp.models.EnterpriseData;
import com.coursework.miwrp.models.Results;

import java.io.*;
import java.util.*;
import java.util.Random;

public class SimpleNeuralNetwork {
    private final int inputSize = 15;
    private final int outputSize = 3;
    private final int[] layers = {128, 128, 64, 64, 32, 16, 8, 4};

    private final List<float[][]> weights = new ArrayList<>();
    private final List<float[]> biases = new ArrayList<>();
    public final List<String> logs = new ArrayList<>();

    public SimpleNeuralNetwork() {
        Random rand = new Random();
        int prev = inputSize;
        for (int size : layers) {
            weights.add(randomMatrix(size, prev, rand));
            biases.add(randomVector(size, rand));
            prev = size;
        }
        weights.add(randomMatrix(outputSize, prev, rand));
        biases.add(randomVector(outputSize, rand));
    }

    private float[][] randomMatrix(int rows, int cols, Random rand) {
        float[][] m = new float[rows][cols];
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++)
                m[i][j] = rand.nextFloat() - 0.5f;
        return m;
    }

    private float[] randomVector(int size, Random rand) {
        float[] v = new float[size];
        for (int i = 0; i < size; i++)
            v[i] = rand.nextFloat() - 0.5f;
        return v;
    }

    private float sigmoid(float x) {
        return (float) (1 / (1 + Math.exp(-x)));
    }

    private float sigmoidDerivative(float x) {
        float s = sigmoid(x);
        return s * (1 - s);
    }

    private float[] applySigmoid(float[] input) {
        float[] result = new float[input.length];
        for (int i = 0; i < input.length; i++) {
            result[i] = sigmoid(input[i]);
        }
        return result;
    }

    private float[] forward(float[] input) {
        if (input.length != inputSize) {
            throw new IllegalArgumentException("Input array size " + input.length + " doesn't match expected size " + inputSize);
        }

        float[] a = input;
        logs.clear();

        for (int l = 0; l < weights.size(); l++) {
            float[] z = new float[weights.get(l).length];
            for (int i = 0; i < z.length; i++) {
                float sum = biases.get(l)[i];
                for (int j = 0; j < a.length; j++)
                    sum += weights.get(l)[i][j] * a[j];
                z[i] = sum;
            }
            logs.add("Layer " + (l + 1) + " Z: " + Arrays.toString(z));
            a = applySigmoid(z);
            logs.add("Layer " + (l + 1) + " A: " + Arrays.toString(a));
        }
        return a;
    }

    public Results predict(float[] input, EnterpriseData enterprise, String method) {
        float[] out = forward(input);
        Results result = new Results();
        result.setEnterprise(enterprise);
        result.setResidualWastePercentage(out[0] * 100);
        result.setPredictedCo2Emission(out[1] * 1000);
        result.setPredictedEfficiency(out[2] * 100);
        result.setOptimalMethod(method);
        return result;
    }

    public void train(List<float[]> X, List<float[]> Y, int epochs, float learningRate) {
        for (int epoch = 0; epoch < epochs; epoch++) {
            for (int i = 0; i < X.size(); i++) {
                backpropagation(X.get(i), Y.get(i), learningRate);
            }
        }
    }

    private void backpropagation(float[] x, float[] y, float learningRate) {
        List<float[]> activations = new ArrayList<>();
        List<float[]> zs = new ArrayList<>();
        float[] a = x;
        activations.add(a);

        for (int l = 0; l < weights.size(); l++) {
            float[] z = new float[weights.get(l).length];
            for (int i = 0; i < z.length; i++) {
                float sum = biases.get(l)[i];
                for (int j = 0; j < a.length; j++)
                    sum += weights.get(l)[i][j] * a[j];
                z[i] = sum;
            }
            zs.add(z);
            a = applySigmoid(z);
            activations.add(a);
        }

        float[] delta = new float[outputSize];
        for (int i = 0; i < outputSize; i++) {
            delta[i] = (activations.get(activations.size() - 1)[i] - y[i]) * sigmoidDerivative(zs.get(zs.size() - 1)[i]);
        }

        for (int l = weights.size() - 1; l >= 0; l--) {
            float[] prevA = activations.get(l);
            float[] dz = delta;
            float[][] dw = weights.get(l);
            float[] db = biases.get(l);

            for (int i = 0; i < dw.length; i++) {
                for (int j = 0; j < dw[i].length; j++) {
                    dw[i][j] -= learningRate * dz[i] * prevA[j];
                }
                db[i] -= learningRate * dz[i];
            }

            if (l != 0) {
                float[] newDelta = new float[weights.get(l)[0].length];
                for (int i = 0; i < newDelta.length; i++) {
                    float sum = 0;
                    for (int j = 0; j < delta.length; j++)
                        sum += weights.get(l)[j][i] * delta[j];
                    newDelta[i] = sum * sigmoidDerivative(zs.get(l - 1)[i]);
                }
                delta = newDelta;
            }
        }
    }

    public void saveWeights(String path) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(weights);
            out.writeObject(biases);
        }
    }

    public void loadWeights(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            List<?> loadedWeights = (List<?>) in.readObject();
            List<?> loadedBiases = (List<?>) in.readObject();
            weights.clear();
            biases.clear();
            for (Object obj : loadedWeights) weights.add((float[][]) obj);
            for (Object obj : loadedBiases) biases.add((float[]) obj);
        }
    }
}



