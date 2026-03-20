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

            // 2) Наказание по лабораторни резултати
            int labPenalty = labPenalty(m, labs, medLabEffects);

            if (labPenalty == Integer.MIN_VALUE) {
                continue; // опасно лекарство → пропускаме
            }

            score += labPenalty;

            scored.add(new ScoredMedicine(m, score));
        }

        scored.sort((a, b) -> Integer.compare(b.score, a.score));

        int limit = Math.min(3, scored.size());
        List<Medicine> result = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            result.add(scored.get(i).medicine);
        }

        return result;
    }

    private static int scoreSymptoms(
            Medicine m,
            List<UserSymptomWithDetails> userSymptoms,
            List<MedSymptom> medSymptoms
    ) {
        int score = 0;

        for (UserSymptomWithDetails us : userSymptoms) {
            for (MedSymptom ms : medSymptoms) {
                if (ms.medId == m.medicineId && ms.symptomId == us.symptomId) {

                    switch (ms.probability.toLowerCase()) {
                        case "high": score += 3; break;
                        case "medium": score += 2; break;
                        case "low": score += 1; break;
                    }
                }
            }
        }

        return score;
    }

    private static int labPenalty(
            Medicine m,
            List<LabResultFullInfo> labs,
            List<MedLabEffect> medLabEffects
    ) {
        int penalty = 0;

        for (LabResultFullInfo lab : labs) {
            for (MedLabEffect eff : medLabEffects) {
                if (eff.medId == m.medicineId && eff.parameterId == lab.parameterId) {

                    if (lab.value > lab.max || lab.value < lab.min) {
                        return Integer.MIN_VALUE; // опасно!
                    }

                    if (eff.effect.equalsIgnoreCase("increase")) penalty -= 2;
                    if (eff.effect.equalsIgnoreCase("decrease")) penalty -= 1;
                }

            }
        }

        return penalty;
    }

    private static class ScoredMedicine {
        Medicine medicine;
        int score;

        ScoredMedicine(Medicine m, int s) {
            this.medicine = m;
            this.score = s;
        }
    }
}

