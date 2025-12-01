package com.coursework.miwrp.neuralGenerator;

import com.coursework.miwrp.models.EnterpriseData;
import com.coursework.miwrp.models.EnvironmentalParameters;
import com.coursework.miwrp.models.RecyclingProcess;
import com.coursework.miwrp.models.WasteData;
import com.coursework.miwrp.neuralNetwork.FeatureMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class SyntheticDataGenerator {

    public static class Pair {
        public final List<float[]> X;
        public final List<float[]> Y;
        public Pair(List<float[]> X, List<float[]> Y) {
            this.X = X;
            this.Y = Y;
        }
    }

    private static final Random RAND = new Random();

    public static Pair generateDataset(int nSamples) {

        List<float[]> X = new ArrayList<>(nSamples);
        List<float[]> Y = new ArrayList<>(nSamples);

        for (int i = 0; i < nSamples; i++) {

            // ====== 1. Генеруємо "правду" у зрозумілому вигляді ======
            // enterprise
            String[] types = {"metallurgy", "chemical", "energy", "recycling"};
            String type = types[RAND.nextInt(types.length)];

            float annualOutput = randRange(50_000, 800_000);
            String season = RAND.nextBoolean() ? "permanent" : "seasonal";

            // waste
            String[] wasteTypes = {"organic", "plastic", "metal", "mixed"};
            String wasteType = wasteTypes[RAND.nextInt(wasteTypes.length)];

            float wasteAmount  = randRange(1_000, 80_000); // т/рік
            float wasteDensity = randRange(0.2f, 3.0f);

            boolean toxic        = RAND.nextFloat() < (wasteType.equals("metal") || wasteType.equals("mixed") ? 0.7f : 0.3f);
            boolean flammable    = RAND.nextFloat() < (wasteType.equals("plastic") || wasteType.equals("mixed") ? 0.6f : 0.3f);
            boolean biodegradable= wasteType.equals("organic") && RAND.nextFloat() < 0.8f;

            // recycling
            float energyCons = randRange(5_000, 40_000);
            float co2Current = randRange(5_000, 40_000);  // "поточні" викиди
            float cost       = randRange(50_000, 700_000);

            // env
            float storageTemp = randRange(-5f, 40f);
            float humidity    = randRange(20f, 90f);
            float growth      = randRange(-5f, 20f);

            // ====== 2. Формуємо X у ТОЧНО тих же шкалах, що й FeatureMapper ======
            float[] x = new float[22];
            int j = 0;

            // type one-hot
            x[j++] = type.equals("metallurgy") ? 1f : 0f;
            x[j++] = type.equals("chemical")   ? 1f : 0f;
            x[j++] = type.equals("energy")     ? 1f : 0f;
            x[j++] = type.equals("recycling")  ? 1f : 0f;

            x[j++] = annualOutput / FeatureMapper.MAX_ANNUAL_OUTPUT;

            x[j++] = season.equals("permanent") ? 1f : 0f;
            x[j++] = season.equals("seasonal")  ? 1f : 0f;

            x[j++] = wasteType.equals("organic") ? 1f : 0f;
            x[j++] = wasteType.equals("plastic") ? 1f : 0f;
            x[j++] = wasteType.equals("metal")   ? 1f : 0f;
            x[j++] = wasteType.equals("mixed")   ? 1f : 0f;

            x[j++] = wasteAmount / FeatureMapper.MAX_WASTE_AMOUNT;
            x[j++] = wasteDensity / FeatureMapper.MAX_WASTE_DENSITY;

            x[j++] = toxic ? 1f : 0f;
            x[j++] = flammable ? 1f : 0f;
            x[j++] = biodegradable ? 1f : 0f;

            x[j++] = energyCons / FeatureMapper.MAX_ENERGY_CONS;
            x[j++] = co2Current / FeatureMapper.MAX_CO2;
            x[j++] = cost / FeatureMapper.MAX_COST;

            x[j++] = storageTemp / FeatureMapper.MAX_TEMP;
            x[j++] = humidity / 100f;
            x[j++] = (growth + 10f) / 40f;

            // ====== 3. "Реалістична" формула для цільових значень Y ======

            // базова ефективність
            float eff = 0.4f;

            if (wasteType.equals("organic")) eff += 0.15f;
            if (wasteType.equals("plastic")) eff += 0.05f;
            if (wasteType.equals("metal"))   eff += 0.05f;

            if (biodegradable) eff += 0.15f;
            if (toxic)         eff -= 0.05f;
            if (flammable)     eff -= 0.03f;

            // трохи впливу енергоспоживання – чим більше енергії, тим можна вище ефективність
            eff += (energyCons / FeatureMapper.MAX_ENERGY_CONS) * 0.15f;

            // clamp
            eff = clamp(eff, 0.1f, 0.95f);

            float residual = 1f - eff;

            // CO2 – залежить від кількості, токсичності, способу
            float toxicityFactor  = toxic ? 1.4f : 1.0f;
            float flammFactor     = flammable ? 1.2f : 1.0f;
            float biodegFactor    = biodegradable ? 0.8f : 1.0f;

            float co2 = wasteAmount * 0.3f * toxicityFactor * flammFactor * biodegFactor;
            co2 = clamp(co2, 0f, FeatureMapper.MAX_CO2);

            // вибір оптимального методу
            int methodIdx; // 0 - Sep, 1 - Inc, 2 - Comp
            if (toxic || flammable) {
                methodIdx = 1; // Incineration
            } else if (wasteType.equals("organic") && biodegradable) {
                methodIdx = 2; // Composting
            } else {
                methodIdx = 0; // Separation
            }

            float pSep  = (methodIdx == 0) ? 0.7f : 0.15f;
            float pInc  = (methodIdx == 1) ? 0.7f : 0.15f;
            float pComp = (methodIdx == 2) ? 0.7f : 0.15f;

            // нормалізуємо CO2 для виходу
            float co2Norm = co2 / FeatureMapper.MAX_CO2;

            float[] y = new float[6];
            y[0] = residual;
            y[1] = co2Norm;
            y[2] = eff;
            y[3] = pSep;
            y[4] = pInc;
            y[5] = pComp;

            X.add(x);
            Y.add(y);
        }

        return new Pair(X, Y);
    }


    // ----------------- генеруємо "підприємство" -----------------

    private static EnterpriseData randomEnterprise() {
        EnterpriseData e = new EnterpriseData();

        // ----- type -----
        String[] types = {"metallurgy", "chemical", "energy", "recycling"};
        String type = types[RAND.nextInt(types.length)];
        e.setType(type);

        // ----- annualOutput (10k – 1M т/рік) -----
        float annualOutput = uniform(10_000f, 1_000_000f);
        e.setAnnualOutput(annualOutput);

        // ----- seasonality -----
        float p = RAND.nextFloat();
        String season;
        if (p < 0.7f) season = "all_year";
        else if (p < 0.85f) season = "winter";
        else season = "summer";
        e.setSeasonality(season);

        // ----- WasteData -----
        WasteData w = new WasteData();
        w.setEnterprise(e);
        e.setWasteData(w);

        w.setWasteType("synthetic");

        // частка відходів від виробництва (10–60%)
        float wasteFraction = uniform(0.1f, 0.6f);
        float wasteAmount = annualOutput * wasteFraction;
        w.setWasteAmount(wasteAmount);

        // щільність залежить від типу
        float baseDensity;
        switch (type) {
            case "metallurgy" -> baseDensity = 3.0f;
            case "chemical"  -> baseDensity = 1.2f;
            case "energy"    -> baseDensity = 0.6f;
            case "recycling" -> baseDensity = 0.8f;
            default          -> baseDensity = 1.0f;
        }
        w.setWasteDensity(clamp(baseDensity + gauss(0f, 0.2f), 0.1f, 5f));

        // токсичність / займистість / біорозкладність залежно від типу
        boolean toxic = (type.equals("chemical")  && RAND.nextFloat() < 0.7f)
                || (type.equals("energy")    && RAND.nextFloat() < 0.3f)
                || (type.equals("metallurgy")&& RAND.nextFloat() < 0.2f);

        boolean flammable = (type.equals("energy")   && RAND.nextFloat() < 0.6f)
                || (type.equals("chemical") && RAND.nextFloat() < 0.4f);

        boolean biodegradable = (type.equals("recycling") && RAND.nextFloat() < 0.8f)
                || (type.equals("energy")   && RAND.nextFloat() < 0.3f);

        w.setToxic(toxic);
        w.setFlammable(flammable);
        w.setBiodegradable(biodegradable);

        // ----- EnvironmentalParameters -----
        EnvironmentalParameters env = new EnvironmentalParameters();
        env.setEnterprise(e);
        e.setEnvironmentalParameters(env);

        env.setEnvironmentHumidity(uniform(30f, 90f));  // %
        env.setStorageTemperature(uniform(-10f, 40f));  // °C
        env.setExpectedGrowth(uniform(-5f, 25f));       // %/рік

        // ----- RecyclingProcess -----
        RecyclingProcess rp = new RecyclingProcess();
        rp.setEnterprise(e);
        e.setRecyclingProcess(rp);

        String[] methods = {"incineration", "mechanical", "chemical", "biological"};
        String method = methods[RAND.nextInt(methods.length)];
        rp.setMethod(method);

        // базова ефективність від методу
        float effBase = switch (method) {
            case "incineration" -> 0.65f;
            case "mechanical"   -> 0.70f;
            case "chemical"     -> 0.60f;
            case "biological"   -> 0.55f;
            default             -> 0.60f;
        };

        // корекції від токсичності / біорозкладності / зростання
        if (toxic) effBase -= 0.08f;
        if (!biodegradable && method.equals("biological")) effBase -= 0.15f;
        if (w.getWasteDensity() > 2.5f) effBase -= 0.05f;

        // інвестують у технології при високому очікуваному рості
        effBase += env.getExpectedGrowth() * 0.002f; // +0.02 при +10%

        effBase = clamp(effBase + gauss(0f, 0.03f), 0.1f, 0.95f);
        rp.setEfficiency(effBase * 100f);

        // енерговитрати (MWh/рік) – залежить від методу + кількості відходів
        float energyPerTon = switch (method) {
            case "incineration" -> 0.4f;   // MWh/тонну
            case "mechanical"   -> 0.25f;
            case "chemical"     -> 0.35f;
            case "biological"   -> 0.22f;
            default             -> 0.3f;
        };
        float energyConsumption = energyPerTon * wasteAmount;
        rp.setEnergyConsumption(energyConsumption);

        // CO₂ (т/рік) — сильна залежність від методу + токсичності/займистості
        float co2PerTon = switch (method) {
            case "incineration" -> 0.9f;
            case "mechanical"   -> 0.2f;
            case "chemical"     -> 0.6f;
            case "biological"   -> 0.3f;
            default             -> 0.4f;
        };
        if (toxic)      co2PerTon += 0.1f;
        if (flammable)  co2PerTon += 0.05f;
        float co2Emission = co2PerTon * wasteAmount;
        rp.setCo2Emission(co2Emission);

        // вартість (умовна) і час процесу
        float costPerTon = switch (method) {
            case "incineration" -> 70f;
            case "mechanical"   -> 50f;
            case "chemical"     -> 90f;
            case "biological"   -> 60f;
            default             -> 60f;
        };
        rp.setCost(costPerTon * wasteAmount);

        float timeHours = switch (method) {
            case "incineration" -> 6f;
            case "mechanical"   -> 8f;
            case "chemical"     -> 24f;
            case "biological"   -> 48f;
            default             -> 12f;
        };
        rp.setProcessTime(timeHours);

        return e;
    }

    // ----------------- тарґети (Y) -----------------

    private static float[] computeTargets(EnterpriseData e) {
        float[] y = new float[3];

        WasteData w = e.getWasteData();
        RecyclingProcess rp = e.getRecyclingProcess();
        EnvironmentalParameters env = e.getEnvironmentalParameters();

        float efficiency = rp != null && rp.getEfficiency() != null
                ? rp.getEfficiency() / 100f
                : 0.5f;

        float wasteAmount = (w != null && w.getWasteAmount() != null)
                ? w.getWasteAmount()
                : 0f;

        boolean toxic = w != null && Boolean.TRUE.equals(w.getToxic());
        boolean biodegradable = w != null && Boolean.TRUE.equals(w.getBiodegradable());

        float humidity = (env != null && env.getEnvironmentHumidity() != null)
                ? env.getEnvironmentHumidity()
                : 50f;

        // 1) Residual waste fraction (0..1)
        float residual = 1f - efficiency;  // базово
        if (biodegradable && efficiency > 0.7f) residual *= 0.7f;
        if (toxic) residual *= 1.2f;
        if (humidity > 80f) residual *= 1.05f;
        residual = clamp(residual, 0f, 1f);
        y[0] = residual; // NN вихід *100 → %

        // 2) CO₂ нормований (0..1)
        float co2 = (rp != null && rp.getCo2Emission() != null)
                ? rp.getCo2Emission()
                : wasteAmount * 0.4f;
        float co2Norm = co2 / 500_000f; // умовний максимум
        y[1] = clamp(co2Norm, 0f, 1f);

        // 3) Ефективність (0..1)
        y[2] = clamp(efficiency, 0f, 1f);

        return y;
    }

    // ----------------- утиліти -----------------

    private static float uniform(float min, float max) {
        return min + RAND.nextFloat() * (max - min);
    }

    private static float gauss(float mean, float std) {
        return (float) (mean + RAND.nextGaussian() * std);
    }

    private static float randRange(float min, float max) {
        return min + RAND.nextFloat() * (max - min);
    }

    private static float randRange(int min, int max) {
        return min + RAND.nextInt(max - min + 1);
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
