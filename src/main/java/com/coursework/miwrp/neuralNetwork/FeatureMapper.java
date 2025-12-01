package com.coursework.miwrp.neuralNetwork;

import com.coursework.miwrp.models.EnterpriseData;
import com.coursework.miwrp.models.EnvironmentalParameters;
import com.coursework.miwrp.models.RecyclingProcess;
import com.coursework.miwrp.models.WasteData;

public class FeatureMapper {

    public static final float MAX_ANNUAL_OUTPUT   = 1_000_000f;
    public static final float MAX_WASTE_AMOUNT    = 100_000f;
    public static final float MAX_WASTE_DENSITY   = 5f;
    public static final float MAX_ENERGY_CONS     = 50_000f;
    public static final float MAX_CO2             = 50_000f;
    public static final float MAX_COST            = 1_000_000f;
    public static final float MAX_TEMP            = 100f;

    public static float[] toInputVector(EnterpriseData e) {

        float[] x = new float[22];
        int i = 0;

        // ---------- 1. Enterprise type (one-hot: metallurgy, chemical, energy, recycling) ----------
        String type = low(e.getType());
        x[i++] = type.equals("metallurgy") ? 1f : 0f;
        x[i++] = type.equals("chemical")   ? 1f : 0f;
        x[i++] = type.equals("energy")     ? 1f : 0f;
        x[i++] = type.equals("recycling")  ? 1f : 0f;

        // ---------- 2. Annual output ----------
        x[i++] = safe(e.getAnnualOutput()) / MAX_ANNUAL_OUTPUT;

        // ---------- 3. Seasonality (Permanent / Seasonal) ----------
        String season = low(e.getSeasonality());
        x[i++] = season.equals("permanent") ? 1f : 0f;
        x[i++] = season.equals("seasonal")  ? 1f : 0f;

        // ---------- 4. Waste data ----------
        WasteData w = e.getWasteData();
        if (w != null) {
            String wt = low(w.getWasteType());
            // organic / plastic / metal / mixed
            x[i++] = wt.equals("organic") ? 1f : 0f;
            x[i++] = wt.equals("plastic") ? 1f : 0f;
            x[i++] = wt.equals("metal")   ? 1f : 0f;
            x[i++] = wt.equals("mixed")   ? 1f : 0f;

            x[i++] = safe(w.getWasteAmount())  / MAX_WASTE_AMOUNT;
            x[i++] = safe(w.getWasteDensity()) / MAX_WASTE_DENSITY;

            x[i++] = bool01(w.getToxic());
            x[i++] = bool01(w.getFlammable());
            x[i++] = bool01(w.getBiodegradable());
        } else {
            // 4 типи + amount + density + 3 прапорці = 9 фіч
            for (int k = 0; k < 9; k++) x[i++] = 0f;
        }

        // ---------- 5. Recycling process ----------
        RecyclingProcess rp = e.getRecyclingProcess();
        if (rp != null) {
            x[i++] = safe(rp.getEnergyConsumption()) / MAX_ENERGY_CONS;
            x[i++] = safe(rp.getCo2Emission())       / MAX_CO2;
            x[i++] = safe(rp.getCost())              / MAX_COST;
        } else {
            x[i++] = x[i++] = x[i++] = 0f;
        }

        // ---------- 6. Environmental params ----------
        EnvironmentalParameters env = e.getEnvironmentalParameters();
        if (env != null) {
            x[i++] = safe(env.getStorageTemperature()) / MAX_TEMP;
            x[i++] = safe(env.getEnvironmentHumidity()) / 100f;
            x[i++] = (safe(env.getExpectedGrowth()) + 10f) / 40f; // -10..30 → 0..1
        } else {
            x[i++] = x[i++] = x[i++] = 0f;
        }

        return x;
    }


    private static float safe(Float f) {
        return f != null ? f : 0f;
    }

    private static float bool01(Boolean b) {
        return (b != null && b) ? 1f : 0f;
    }

    private static String low(String s) {
        return s == null ? "" : s.trim().toLowerCase();
    }

}
