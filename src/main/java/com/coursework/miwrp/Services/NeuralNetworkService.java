package com.coursework.miwrp.Services;

import com.coursework.miwrp.models.EnterpriseData;
import com.coursework.miwrp.models.Results;
import com.coursework.miwrp.neuralGenerator.SyntheticDataGenerator;
import com.coursework.miwrp.neuralNetwork.SimpleNeuralNetwork;
import com.coursework.miwrp.visualizer.TrainingVisualizer;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.util.List;

@Service
public class NeuralNetworkService {

    private final SimpleNeuralNetwork nn = new SimpleNeuralNetwork();
    private static final String WEIGHTS_PATH = "nn-brain/nn-weights.bin";
    private boolean trained = false;

    public NeuralNetworkService() {
        try {
            File f = new File(WEIGHTS_PATH);
            if (f.exists()) {
                nn.loadWeights(WEIGHTS_PATH);
                trained = true;

                // Оцінюємо якість завантаженої моделі на невеликому synthetic-наборі
                SyntheticDataGenerator.Pair evalData =
                        SyntheticDataGenerator.generateDataset(5_000);
                float rmse = nn.evaluateRMSE(evalData.X, evalData.Y);

                System.out.println(
                        "[NN] Weights loaded from " + WEIGHTS_PATH +
                                " | eval RMSE = " + rmse + "%"
                );
            } else {
                System.out.println("[NN] No weight file found, network not trained yet.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("[NN] Error loading weights, using random init.");
        }
    }

    public synchronized void trainOnSyntheticDataIfNeeded() throws IOException {
        if (trained) {
            System.out.println("[NN] Already trained, skipping synthetic training");
            return;
        }
        doSyntheticTraining();
        trained = true;
    }

    public synchronized void retrainOnSyntheticData() throws IOException {
        doSyntheticTraining();
        trained = true;
    }

    private void doSyntheticTraining() throws IOException {
        int samples = 50_000;
        int epochs = 50;
        float lr = 0.001f;

        // 1) Генеруємо тренувальний датасет
        SyntheticDataGenerator.Pair trainData =
                SyntheticDataGenerator.generateDataset(samples);

        List<float[]> X = trainData.X;
        List<float[]> Y = trainData.Y;

        System.out.println("[NN] Start synthetic training: " +
                samples + " samples, epochs=" + epochs + ", lr=" + lr);

        // 2) Зберігаємо стан ваг "до навчання" для порівняння на гістограмах
        nn.snapshotWeightsBeforeTraining();

        // 3) Навчання
        nn.train(X, Y, epochs, lr);

        // 4) Train-set MSE & RMSE
        float trainMse  = nn.evaluate(X, Y);
        float trainRmse = (float) Math.sqrt(trainMse);
        System.out.println(
                "[NN] Final train MSE = " + trainMse +
                        " | RMSE = " + trainRmse
        );

        // 5) Окремий eval-набір — щоб оцінити узагальнення
        SyntheticDataGenerator.Pair evalData =
                SyntheticDataGenerator.generateDataset(10_000);
        float evalMse  = nn.evaluate(evalData.X, evalData.Y);
        float evalRmse = (float) Math.sqrt(evalMse);
        System.out.println(
                "[NN] Eval MSE = " + evalMse +
                        " | RMSE = " + evalRmse
        );

        // 6) Зберігаємо ваги
        nn.saveWeights(WEIGHTS_PATH);
        nn.saveWeightsAsCsv("nn-brain/weights.csv");
        System.out.println("[NN] Weights saved → " + WEIGHTS_PATH + " + weights.csv");

        // 7) Генеруємо графіки для презентації
        try {
            TrainingVisualizer.plotLossCurves(nn, "training_metrics.png");
            TrainingVisualizer.plotWeightsHistogram(nn, 0, "graphs/weights_layer1_before_after.png");
            TrainingVisualizer.plotWeightsHistogram(nn, 1, "graphs/weights_layer2_before_after.png");
            TrainingVisualizer.plotWeightsHistogram(nn, 2, "graphs/weights_layer3_before_after.png");
            TrainingVisualizer.plotLayerWeightChanges(nn, "graphs/weights_delta_per_layer.png");
            TrainingVisualizer.plotFinalRmseComparison(trainRmse, evalRmse, "graphs/rmse_train_eval.png");
        } catch (Exception ex) {
            System.err.println("[NN] Failed to generate plots: " + ex.getMessage());
        }

        System.out.println("[NN] Synthetic training finished.");
    }


    public Results predict(float[] input, EnterpriseData enterprise) {
        return nn.predict(input, enterprise);
    }
}
