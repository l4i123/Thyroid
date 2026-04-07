package com.example.thyroidsymptomcheck.data.ViewModel;

import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.MedLabEffect;
import com.example.thyroidsymptomcheck.data.entities.MedSymptom;
import com.example.thyroidsymptomcheck.data.entities.Medicine;

import java.util.ArrayList;
import java.util.List;

public class OptimizationSolver {

    public static List<Medicine> solve(
            List<Medicine> meds,
            List<UserSymptomWithDetails> symptoms,
            List<LabResultFullInfo> labs,
            List<MedSymptom> medSymptoms,
            List<MedLabEffect> medLabEffects
    ) {
        List<ScoredMedicine> scored = new ArrayList<>();

        for (Medicine m : meds) {
            int score = 0;

            // 1) Полза по симптоми
            score += scoreSymptoms(m, symptoms, medSymptoms);

            // 2) Ефект върху лабораторни показатели
            score += scoreLabs(m, labs, medLabEffects);

            scored.add(new ScoredMedicine(m, score));
        }

        // Сортиране по най-висок резултат
        scored.sort((a, b) -> Integer.compare(b.score, a.score));

        List<Medicine> result = new ArrayList<>();
        int limit = Math.min(3, scored.size());
        for (int i = 0; i < limit; i++) {
            if (scored.get(i).score > 0) { // Препоръчваме само ако има полза
                result.add(scored.get(i).medicine);
            }
        }
        return result;
    }

    private static int scoreSymptoms(Medicine m, List<UserSymptomWithDetails> userSymptoms, List<MedSymptom> medSymptoms) {
        int score = 0;
        for (UserSymptomWithDetails us : userSymptoms) {
            for (MedSymptom ms : medSymptoms) {
                if (ms.medId == m.medicineId && ms.symptomId == us.symptomId) {
                    String prob = ms.probability.toLowerCase();
                    if (prob.equals("high") || prob.equals("treatment")) score += 5;
                    else if (prob.equals("medium")) score += 3;
                    else score += 1;
                }
            }
        }
        return score;
    }

    private static int scoreLabs(Medicine m, List<LabResultFullInfo> labs, List<MedLabEffect> medLabEffects) {
        int score = 0;
        for (LabResultFullInfo lab : labs) {
            for (MedLabEffect eff : medLabEffects) {
                if (eff.medId == m.medicineId && eff.parameterId == lab.parameterId) {
                    boolean isHigh = lab.value > lab.max;
                    boolean isLow = lab.value < lab.min;

                    // Ако параметърът е ВИСОК и лекарството го НАМАЛЯВА -> БОНУС
                    if (isHigh && eff.effect.equalsIgnoreCase("decrease")) score += 10;
                    
                    // Ако параметърът е НИСЪК и лекарството го УВЕЛИЧАВА -> БОНУС
                    if (isLow && eff.effect.equalsIgnoreCase("increase")) score += 10;

                    // АКО ЛЕКАРСТВОТО ВЛОШАВА СЪСТОЯНИЕТО -> ГОЛЯМО НАКАЗАНИЕ
                    if (isHigh && eff.effect.equalsIgnoreCase("increase")) score -= 20;
                    if (isLow && eff.effect.equalsIgnoreCase("decrease")) score -= 20;
                }
            }
        }
        return score;
    }

    private static class ScoredMedicine {
        Medicine medicine;
        int score;
        ScoredMedicine(Medicine m, int s) { this.medicine = m; this.score = s; }
    }
}
