package com.coursework.miwrp.visualizer;

import com.coursework.miwrp.neuralNetwork.SimpleNeuralNetwork;
import org.knowm.xchart.style.AxesChartStyler;
import org.knowm.xchart.*;
import org.knowm.xchart.style.Styler;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


public class TrainingVisualizer {

    private static void applyDarkThemeCommon(AxesChartStyler styler) {
        Color bg   = Color.decode("#020617");
        Color text = Color.decode("#e5e7eb");
        Color grid = new Color(70, 70, 70);

        // фон
        styler.setChartBackgroundColor(bg);
        styler.setPlotBackgroundColor(bg);

        // текст
        styler.setChartFontColor(text);
        styler.setAxisTickLabelsColor(text);
        styler.setXAxisTitleColor(text);
        styler.setYAxisTitleColor(text);

        // сітка
        styler.setPlotGridLinesVisible(true);
        styler.setPlotGridLinesColor(grid);

        // легенда (фон + рамка; сам текст бере chartFontColor)
        styler.setLegendBackgroundColor(bg);
        styler.setLegendBorderColor(grid);
    }

    public static void plotLossCurves(SimpleNeuralNetwork nn, String filenamePng) throws IOException {
        int epochs = nn.mseHistory.size();
        List<Integer> epochIdx = new ArrayList<>();
        for (int i = 0; i < epochs; i++) epochIdx.add(i);

        XYChart chart = new XYChartBuilder()
                .width(900)
                .height(500)
                .title("Training metrics")
                .xAxisTitle("Epoch")
                .yAxisTitle("Value")
                .build();

        // Темна тема, але зі світлим текстом
        applyDarkThemeCommon((AxesChartStyler) chart.getStyler());
        chart.getStyler().setLegendPosition(Styler.LegendPosition.InsideNE);

        // Додаємо серії
        chart.addSeries("MSE", epochIdx, nn.mseHistory);
        chart.addSeries("RMSE", epochIdx, nn.rmseHistory);

        // Яскраві кольори серій (щоб не зливалися)
        Color mseColor  = new Color(59, 130, 246);  // синій
        Color rmseColor = new Color(234, 179, 8);   // жовтий

        chart.getStyler().setSeriesColors(new Color[]{mseColor, rmseColor});

        BitmapEncoder.saveBitmap(chart, filenamePng, BitmapEncoder.BitmapFormat.PNG);
    }

    // Перетворення всіх ваг шару у список чисел
    private static List<Float> flattenWeights(float[][] w) {
        List<Float> vals = new ArrayList<>();
        for (float[] row : w) {
            for (float v : row) vals.add(v);
        }
        return vals;
    }

    public static void plotWeightsHistogram(SimpleNeuralNetwork nn,
                                            int layerIndex,
                                            String filenamePng) throws IOException {

        float[][] wBefore = nn.initialWeightsSnapshot.get(layerIndex);
        float[][] wAfter  = nn.weights.get(layerIndex);

        List<Float> before = flattenWeights(wBefore);
        List<Float> after  = flattenWeights(wAfter);

        Histogram histogramBefore = new Histogram(before, 40);
        Histogram histogramAfter  = new Histogram(after, 40);

        CategoryChart chart = new CategoryChartBuilder()
                .width(900).height(500)
                .title("Weights distribution - layer " + (layerIndex + 1))
                .xAxisTitle("Value bins")
                .yAxisTitle("Count")
                .build();

        AxesChartStyler styler = (AxesChartStyler) chart.getStyler();
        applyDarkThemeCommon(styler);
        styler.setLegendPosition(Styler.LegendPosition.InsideNE);

        styler.setXAxisTicksVisible(false);

        chart.addSeries("Before", histogramBefore.getxAxisData(), histogramBefore.getyAxisData());
        chart.addSeries("After",  histogramAfter.getxAxisData(),  histogramAfter.getyAxisData());

        // Кольори для стовпчиків
        Color beforeColor = new Color(59, 130, 246);  // синій
        Color afterColor  = new Color(234, 179, 8);   // жовтий
        chart.getStyler().setSeriesColors(new Color[]{beforeColor, afterColor});

        BitmapEncoder.saveBitmap(chart, filenamePng, BitmapEncoder.BitmapFormat.PNG);
    }
    public static void plotLayerWeightChanges(SimpleNeuralNetwork nn,
                                              String filenamePng) throws IOException {

        int L = nn.weights.size();
        List<String> layerNames = new ArrayList<>();
        List<Double> avgChanges = new ArrayList<>();

        for (int l = 0; l < L; l++) {
            float[][] before = nn.initialWeightsSnapshot.get(l);
            float[][] after  = nn.weights.get(l);

            double sumAbsDiff = 0.0;
            int count = 0;

            for (int i = 0; i < before.length; i++) {
                for (int j = 0; j < before[i].length; j++) {
                    sumAbsDiff += Math.abs(after[i][j] - before[i][j]);
                    count++;
                }
            }
            double avg = (count > 0) ? sumAbsDiff / count : 0.0;
            avgChanges.add(avg);
            layerNames.add("Layer " + (l + 1));
        }

        CategoryChart chart = new CategoryChartBuilder()
                .width(900).height(500)
                .title("Average weight change per layer")
                .xAxisTitle("Layer")
                .yAxisTitle("Average |Δweight|")
                .build();

        AxesChartStyler styler = (AxesChartStyler) chart.getStyler();
        applyDarkThemeCommon(styler);
        styler.setLegendVisible(false);

        chart.addSeries("Δweights", layerNames, avgChanges);

        BitmapEncoder.saveBitmap(chart, filenamePng, BitmapEncoder.BitmapFormat.PNG);
    }
    public static void plotFinalRmseComparison(float trainRmse,
                                               float evalRmse,
                                               String filenamePng) throws IOException {

        List<String> names = List.of("Train", "Eval");
        List<Double> values = List.of((double) trainRmse, (double) evalRmse);

        CategoryChart chart = new CategoryChartBuilder()
                .width(600).height(400)
                .title("Final RMSE: train vs eval")
                .xAxisTitle("Dataset")
                .yAxisTitle("RMSE")
                .build();

        AxesChartStyler styler = (AxesChartStyler) chart.getStyler();
        applyDarkThemeCommon(styler);
        styler.setLegendVisible(false);

        chart.addSeries("RMSE", names, values);

        BitmapEncoder.saveBitmap(chart, filenamePng, BitmapEncoder.BitmapFormat.PNG);
    }


}
