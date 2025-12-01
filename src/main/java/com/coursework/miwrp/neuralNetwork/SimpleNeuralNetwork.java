package com.coursework.miwrp.neuralNetwork;

import com.coursework.miwrp.models.EnterpriseData;
import com.coursework.miwrp.models.Results;

import java.io.*;
import java.util.*;

import static com.coursework.miwrp.neuralNetwork.FeatureMapper.MAX_CO2;

public class SimpleNeuralNetwork {

    public static final int INPUT_SIZE  = 22;
//    public static final int HIDDEN1     = 32;
//    public static final int HIDDEN2     = 16;
    public static final int OUTPUT_SIZE = 6;

    private final int inputSize  = INPUT_SIZE;
    private final int outputSize = OUTPUT_SIZE;
    private final int[] layers = {64, 32, 16};

    public final List<float[][]> weights = new ArrayList<>();
    private final List<float[]> biases = new ArrayList<>();
    public final List<String> logs = new ArrayList<>();

    public final List<Float> mseHistory  = new ArrayList<>();
    public final List<Float> rmseHistory = new ArrayList<>();

    // збережемо ще стан ваг ДО навчання для порівняння
    public List<float[][]> initialWeightsSnapshot;

    public SimpleNeuralNetwork() {
        Random rand = new Random();
        int prev = inputSize;

        // приховані шари
        for (int size : layers) {
            weights.add(randomMatrix(size, prev, rand));
            biases.add(randomVector(size, rand));
            prev = size;
        }
        // вихідний шар
        weights.add(randomMatrix(outputSize, prev, rand));
        biases.add(randomVector(outputSize, rand));
    }

    // He-ініціалізація для ReLU
    private float[][] randomMatrix(int rows, int cols, Random rand) {
        float[][] m = new float[rows][cols];
        double scale = Math.sqrt(2.0 / cols);
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                m[i][j] = (float) (rand.nextGaussian() * scale);
            }
        }
        return m;
    }

    private float[] randomVector(int size, Random rand) {
        float[] v = new float[size];
        Arrays.fill(v, 0f);
        return v;
    }

    // ---- активації ----

    private float sigmoid(float x) {
        return (float) (1.0 / (1.0 + Math.exp(-x)));
    }

    private float sigmoidDerivative(float x) {
        float s = sigmoid(x);
        return s * (1 - s);
    }

    private float relu(float x) {
        return Math.max(0f, x);
    }

    private float reluDerivative(float x) {
        return x > 0f ? 1f : 0f;
    }

    private float[] applyActivation(float[] input, boolean isOutputLayer) {
        float[] result = new float[input.length];
        if (isOutputLayer) {
            // ВИХІДНИЙ ШАР — SIGMOID
            for (int i = 0; i < input.length; i++) {
                result[i] = sigmoid(input[i]);
            }
        } else {
            // ПРИХОВАНІ ШАРИ — ReLU
            for (int i = 0; i < input.length; i++) {
                result[i] = relu(input[i]);
            }
        }
        return result;
    }

    // -------- FORWARD (з логами / для train) --------

    private float[] forward(float[] input,
                            List<float[]> activationsOut,
                            List<float[]> zsOut) {
        if (input.length != inputSize) {
            throw new IllegalArgumentException(
                    "Input size " + input.length + " != " + inputSize);
        }

        float[] a = input;
        if (activationsOut != null) activationsOut.add(a);
        if (zsOut != null) zsOut.clear();

        logs.clear();

        int L = weights.size();

        for (int l = 0; l < L; l++) {
            float[][] w = weights.get(l);
            float[] b = biases.get(l);

            float[] z = new float[w.length];
            for (int i = 0; i < w.length; i++) {
                float sum = b[i];
                for (int j = 0; j < a.length; j++) {
                    sum += w[i][j] * a[j];
                }
                z[i] = sum;
            }
            if (zsOut != null) zsOut.add(z);

            boolean isOutputLayer = (l == L - 1);
            a = applyActivation(z, isOutputLayer);

            if (activationsOut != null) activationsOut.add(a);

            logs.add("Layer " + (l + 1) + " Z: " + Arrays.toString(z));
            logs.add("Layer " + (l + 1) + " A: " + Arrays.toString(a));
        }
        return a;
    }

    // -------- ЛЕГКИЙ FORWARD ДЛЯ PREDICT --------

    public float[] forwardSingle(float[] input) {
        // просто використовуємо той самий forward,
        // але без збирання проміжних значень
        return forward(input, null, null);
    }

    // ---- help-функції для постобробки виходу ----

    private float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private int argmax(float[] arr, int from, int to) {
        int best = from;
        float bestVal = arr[from];
        for (int i = from + 1; i < to; i++) {
            if (arr[i] > bestVal) {
                bestVal = arr[i];
                best = i;
            }
        }
        return best;
    }

    // -------- PREDICT (викликаєш із сервісу) --------

    public Results predict(float[] input, EnterpriseData enterprise) {
        float[] out = forwardSingle(input); // очікуємо довжину 6

        // 0..1 → 0..100%
        float residualPct = clamp(out[0], 0f, 1f) * 100f;
        // 0..1 → 0..MAX_CO2 (наприклад 100_000 кг)
        float co2Kg = clamp(out[1], 0f, 1f) * MAX_CO2;
        // 0..1 → 0..100%
        float effPct = clamp(out[2], 0f, 1f) * 100f;

        // вибір оптимального методу (найбільша ймовірність серед out[3..5])
        int bestIdx = argmax(out, 3, 6); // 3,4,5
        String method;
        switch (bestIdx) {
            case 3 -> method = "Separation";
            case 4 -> method = "Incineration";
            case 5 -> method = "Composting";
            default -> method = "Separation";
        }

        Results r = new Results();
        r.setResidualWastePercentage(residualPct);
        r.setPredictedCo2Emission(co2Kg);
        r.setPredictedEfficiency(effPct);
        r.setOptimalMethod(method);

        // якщо хочеш — можна ще зберігати сирі ймовірності в Results
        // r.setProbSeparation(out[3]); ...

        return r;
    }

    // -------- TRAIN --------

//    public void train(List<float[]> X, List<float[]> Y,
//                      int epochs, float learningRate) {
//        int n = X.size();
//
//        for (int epoch = 0; epoch < epochs; epoch++) {
//            float totalLoss = 0f;
//
//            for (int i = 0; i < n; i++) {
//                totalLoss += backpropagation(X.get(i), Y.get(i), learningRate);
//            }
//
//            float avgLoss = totalLoss / n;
//            float rmse = (float) Math.sqrt(avgLoss);
//            if (epoch % 10 == 0 || epoch == epochs - 1) {
//                System.out.println("Epoch " + epoch + " | loss = " + avgLoss + " | RMSE = " + rmse);
//            }
//        }
//    }

    public void train(List<float[]> X, List<float[]> Y,
                      int epochs, float learningRate) {
        int n = X.size();

        mseHistory.clear();
        rmseHistory.clear();

        // запам’ятали стан "до навчання"
        snapshotWeightsBeforeTraining();

        for (int epoch = 0; epoch < epochs; epoch++) {
            float totalLoss = 0f;

            for (int i = 0; i < n; i++) {
                totalLoss += backpropagation(X.get(i), Y.get(i), learningRate);
            }

            float avgLoss = totalLoss / n;
            float rmse = (float) Math.sqrt(avgLoss);

            mseHistory.add(avgLoss);
            rmseHistory.add(rmse);

            if (epoch % 10 == 0 || epoch == epochs - 1) {
                System.out.println("Epoch " + epoch +
                        " | loss = " + avgLoss +
                        " | RMSE = " + rmse);
            }
        }
    }

    private float backpropagation(float[] x, float[] y, float learningRate) {
        List<float[]> activations = new ArrayList<>();
        List<float[]> zs = new ArrayList<>();

        float[] output = forward(x, activations, zs);

        // MSE
        float loss = 0f;
        for (int i = 0; i < outputSize; i++) {
            float diff = output[i] - y[i];
            loss += diff * diff;
        }
        loss /= outputSize;

        int L = weights.size();
        float[] zLast = zs.get(L - 1);
        float[] delta = new float[outputSize];

        // вихідний шар — sigmoid
        for (int i = 0; i < outputSize; i++) {
            float diff = output[i] - y[i];
            delta[i] = diff * sigmoidDerivative(zLast[i]);
        }

        // backprop по шарах
        for (int l = L - 1; l >= 0; l--) {
            float[][] w = weights.get(l);
            float[] b = biases.get(l);

            float[] prevA = activations.get(l); // a(l)
            float[] dz = delta;                 // δ(l+1) або δ(L)

            // оновлення ваг і біасів
            for (int i = 0; i < w.length; i++) {
                for (int j = 0; j < w[i].length; j++) {
                    w[i][j] -= learningRate * dz[i] * prevA[j];
                }
                b[i] -= learningRate * dz[i];
            }

            // рахуємо delta для попереднього шару
            if (l != 0) {
                float[] zPrev = zs.get(l - 1);
                float[] newDelta = new float[w[0].length];

                for (int i = 0; i < newDelta.length; i++) {
                    float sum = 0f;
                    for (int j = 0; j < dz.length; j++) {
                        sum += w[j][i] * dz[j];
                    }
                    newDelta[i] = sum * reluDerivative(zPrev[i]);
                }
                delta = newDelta;
            }
        }

        return loss;
    }

    // простенька оцінка (MSE на довільному датасеті)
    public float evaluate(List<float[]> X, List<float[]> Y) {
        int n = X.size();
        float total = 0f;
        for (int i = 0; i < n; i++) {
            float[] pred = forward(X.get(i), null, null);
            float loss = 0f;
            for (int j = 0; j < outputSize; j++) {
                float diff = pred[j] - Y.get(i)[j];
                loss += diff * diff;
            }
            loss /= outputSize;
            total += loss;
        }
        return total / n;
    }

    public float evaluateRMSE(List<float[]> X, List<float[]> Y) {
        float mse = evaluate(X, Y);
        return (float) Math.sqrt(mse);
    }

    // -------- save / load --------

    public void saveWeights(String path) throws IOException {
        try (ObjectOutputStream out =
                     new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(weights);
            out.writeObject(biases);
        }
    }

    public void saveWeightsAsCsv(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {

            writer.println("=== WEIGHTS & BIASES EXPORT ===");

            // проходимо всі шари (приховані + вихідний)
            for (int layerIndex = 0; layerIndex < weights.size(); layerIndex++) {
                float[][] w = weights.get(layerIndex);
                float[] b = biases.get(layerIndex);
                int layerNumber = layerIndex + 1;

                // ---------- WEIGHTS ----------
                writer.println();
                writer.println("[LAYER " + layerNumber + " - WEIGHTS]");
                for (float[] row : w) {
                    for (int j = 0; j < row.length; j++) {
                        writer.print(row[j]);
                        if (j < row.length - 1) writer.print(",");
                    }
                    writer.println();
                }

                // ---------- BIASES ----------
                writer.println();
                writer.println("[LAYER " + layerNumber + " - BIASES]");
                for (int i = 0; i < b.length; i++) {
                    writer.print(b[i]);
                    if (i < b.length - 1) writer.print(",");
                }
                writer.println();
            }

            writer.println();
            writer.println("=== END OF EXPORT ===");

            System.out.println("[NN] CSV saved → " + filename);

        } catch (IOException e) {
            System.err.println("[NN] Error saving CSV: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void loadWeights(String path) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in =
                     new ObjectInputStream(new FileInputStream(path))) {
            List<?> loadedWeights = (List<?>) in.readObject();
            List<?> loadedBiases  = (List<?>) in.readObject();
            weights.clear();
            biases.clear();
            for (Object obj : loadedWeights) weights.add((float[][]) obj);
            for (Object obj : loadedBiases)  biases.add((float[]) obj);
        }
    }

    public void snapshotWeightsBeforeTraining() {
        initialWeightsSnapshot = new ArrayList<>();
        for (float[][] w : weights) {
            float[][] copy = new float[w.length][w[0].length];
            for (int i = 0; i < w.length; i++) {
                System.arraycopy(w[i], 0, copy[i], 0, w[i].length);
            }
            initialWeightsSnapshot.add(copy);
        }
    }
}
