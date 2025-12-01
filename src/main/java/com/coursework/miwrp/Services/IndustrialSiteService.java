package com.coursework.miwrp.Services;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import com.coursework.miwrp.DTO.IndustrialSite;

import jakarta.annotation.PostConstruct;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class IndustrialSiteService {
    private List<IndustrialSite> sites = new ArrayList<>();

    @PostConstruct
    public void loadSites() {
        ObjectMapper mapper = new ObjectMapper();
        try (InputStream is = getClass().getResourceAsStream("/data/industrial-sites.json")) {

            if (is == null) {
                throw new IllegalStateException("Файл industrial-sites.json не знайдено в classpath!");
            }
            this.sites = Arrays.asList(mapper.readValue(is, IndustrialSite[].class));

            // 🔹 після завантаження – перераховуємо індекси
            for (IndustrialSite site : sites) {
                int aqi = calculateAirPollutionIndex(site);
                site.setAirPollutionIndex(aqi);

                String impact = calculateImpactLevel(site);
                site.setImpactLevel(impact);

                String rec = calculateRecyclingPotential(site);
                site.setRecyclingPotential(rec);
            }

        } catch (IOException e) {
            throw new RuntimeException("Не вдалося прочитати industrial-sites.json", e);
        }
    }

    public List<IndustrialSite> getAllSites() {
        return sites;
    }

    private double normalize(double value, double maxRef) {
        if (maxRef <= 0) return 0.0;
        double res = value / maxRef * 100.0;
        if (res < 0) return 0.0;
        if (res > 100) return 100.0;
        return res;
    }

    private int calculateAirPollutionIndex(IndustrialSite s) {
        // нормалізуємо показники (чисто модель, не офіційна формула)
        double co2 = s.getAnnualCo2Tons() / 100000.0;        // 0..?
        double tox = s.getToxicityIndex() / 1000.0;          // mg/kg -> коефіцієнт
        double energy = s.getEnergyConsumptionMWh() / 200000.0;

        double base = 30
                + co2 * 40       // CO₂ найбільший вклад
                + tox * 20       // токсичність
                + energy * 10;   // енергоспоживання

        int aqi = (int) Math.round(base);
        // обмежимо в рамках офіційної шкали AQI
        if (aqi < 0) aqi = 0;
        if (aqi > 500) aqi = 500;
        return aqi;
    }

    private String deriveImpactLevelFromAir(int air) {
        if (air < 33) {
            return "low";
        } else if (air < 66) {
            return "medium";
        } else {
            return "high";
        }
    }

    private String calculateRecyclingPotential(IndustrialSite site, int airIdx) {
        double wasteIdx = normalize(site.getAnnualWasteTons(), 200_000.0);
        double co2Idx = normalize(site.getAnnualCo2Tons(), 500_000.0);
        double energyIdx = normalize(site.getEnergyConsumptionMWh(), 1_000_000.0);
        double toxIdx = Math.max(0.0, Math.min(100.0, site.getToxicityIndex()));

        double recIndex =
                0.4 * wasteIdx -   // багато відходів — є що переробляти
                        0.3 * toxIdx -   // токсичність зменшує потенціал
                        0.2 * airIdx +   // якщо забруднення вже велике – трохи мінус
                        0.1 * (100 - co2Idx);// умовно: менший CO2 — простіше покращити ситуацію

        // Бонус за тип
        String type = site.getType() != null ? site.getType().toLowerCase() : "";
        if (type.equals("recycling")) {
            recIndex += 20.0;
        } else if (type.equals("metallurgy")) {
            recIndex += 10.0;
        }

        recIndex = Math.max(0.0, Math.min(100.0, recIndex));

        if (recIndex < 30) {
            return "low";
        } else if (recIndex < 60) {
            return "medium";
        } else if (recIndex < 80) {
            return "high";
        } else {
            return "very-high";
        }
    }

    private String calculateImpactLevel(IndustrialSite s) {
        int aqi = s.getAirPollutionIndex();  // умовно 0–500
        int tox = s.getToxicityIndex();      // mg/kg, умовно 0–3000

        // --- 1. Жорсткі правила (екстремальні випадки) ---

        // Дуже погане повітря або дуже токсичні відходи → одразу high
        if (aqi >= 200 || tox >= 2500) {
            return "high";
        }

        // Дуже чисте повітря і майже нетоксичні відходи → одразу low
        if (aqi <= 40 && tox <= 400) {
            return "low";
        }

        // --- 2. Нормалізація у 0–1 (або трохи вище, але з обмеженням) ---

        // Референтні значення (калібруєш під свої дані)
        final double AQI_REF   = 150.0;  // ~ помірно забруднене повітря
        final double TOX_REF   = 1500.0; // ~ помірна токсичність, mg/kg

        // Нормалізація, але не даємо вилізти далеко за 1.5
        double aqiNorm = Math.min(aqi / AQI_REF, 1.5);   // 0–1.5
        double toxNorm = Math.min(tox / TOX_REF, 1.5);   // 0–1.5

        // --- 3. Зважене комбінування ---

        // AQI важить 60%, токсичність 40%
        double combinedScore = 0.6 * aqiNorm + 0.4 * toxNorm;  // ~0–1.5

        // --- 4. Мʼякі пороги для low / medium / high ---

        if (combinedScore < 0.7) {
            return "low";      // низький інтегральний вплив
        } else if (combinedScore < 1.2) {
            return "medium";   // середній вплив
        } else {
            return "high";     // високий вплив
        }
    }

    private String calculateRecyclingPotential(IndustrialSite s) {
        // приклад: чим менше токсичність і CO₂, тим вищий потенціал
        long co2 = s.getAnnualCo2Tons();
        int tox = s.getToxicityIndex();

        if (co2 < 50000 && tox < 300) return "very-high";
        if (co2 < 150000 && tox < 800) return "high";
        if (co2 < 300000 && tox < 1500) return "medium";
        return "low";
    }

}
