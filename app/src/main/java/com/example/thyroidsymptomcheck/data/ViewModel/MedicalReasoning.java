package com.example.thyroidsymptomcheck.data.ViewModel;



import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;
import com.example.thyroidsymptomcheck.data.model.ConditionType;

import java.util.ArrayList;
import java.util.List;

public class MedicalReasoning {

    public static List<ConditionScore> evaluate(
            List<UserSymptomWithDetails> symptoms,
            List<LabResultFullInfo> labs
    ) {
        int hypo = 0;
        int hyper = 0;
        int vitD = 0;
        int calcium = 0;
        int magnesium = 0;

        // 1) Симптоми
        for (UserSymptomWithDetails s : symptoms) {
            String name = s.symptomName.toLowerCase();

            // Хипотиреоидизъм
            if (name.contains("суха кожа")) hypo += 2;
            if (name.contains("запек")) hypo += 2;
            if (name.contains("умора")) hypo += 1;
            if (name.contains("надебеляване")) hypo += 2;
            if (name.contains("студени крайници")) hypo += 1;

            // Хипертиреоидизъм
            if (name.contains("учестено сърцебиене")) hyper += 2;
            if (name.contains("тревожност")) hyper += 1;
            if (name.contains("отслабване")) hyper += 2;

            // Vit D
            if (name.contains("умора")) vitD += 1;

            // Mg
            if (name.contains("крампи") || name.contains("спазми")) magnesium += 2;
        }

        // 2) Лабораторни
        for (LabResultFullInfo lab : labs) {
            String param = lab.name.toUpperCase();

            boolean low = lab.value < lab.min;
            boolean high = lab.value > lab.max;

            if (param.equals("TSH")) {
                if (high) hypo += 4;
                if (low) hyper += 4;
            }

            if (param.equals("FT4")) {
                if (low) hypo += 4;
                if (high) hyper += 4;
            }

            if (param.equals("VITAMIN D")) {
                if (low) vitD += 4;
            }

            if (param.equals("CALCIUM")) {
                if (low) calcium += 4;
            }

            if (param.equals("MAGNESIUM")) {
                if (low) magnesium += 4;
            }
        }

        List<ConditionScore> result = new ArrayList<>();
        result.add(new ConditionScore(ConditionType.HYPOTHYROIDISM, hypo));
        result.add(new ConditionScore(ConditionType.HYPERTHYROIDISM, hyper));
        result.add(new ConditionScore(ConditionType.VITAMIN_D_DEFICIENCY, vitD));
        result.add(new ConditionScore(ConditionType.CALCIUM_DEFICIENCY, calcium));
        result.add(new ConditionScore(ConditionType.MAGNESIUM_DEFICIENCY, magnesium));

        result.sort((a, b) -> Integer.compare(b.score, a.score));

        return result;
    }

    public static String explain(ConditionScore top, List<UserSymptomWithDetails> symptoms, List<LabResultFullInfo> labs) {
        StringBuilder sb = new StringBuilder();

        switch (top.condition) {
            case HYPOTHYROIDISM:
                sb.append("Симптомите и лабораторните резултати са съвместими с хипотиреоидизъм.\n\n");
                break;
            case HYPERTHYROIDISM:
                sb.append("Симптомите и лабораторните резултати са съвместими с хипертиреоидизъм.\n\n");
                break;
            case VITAMIN_D_DEFICIENCY:
                sb.append("Данните са съвместими с дефицит на витамин D.\n\n");
                break;
            case CALCIUM_DEFICIENCY:
                sb.append("Данните са съвместими с дефицит на калций.\n\n");
                break;
            case MAGNESIUM_DEFICIENCY:
                sb.append("Данните са съвместими с дефицит на магнезий.\n\n");
                break;
        }

        sb.append("Аргументи:\n");

        for (LabResultFullInfo lab : labs) {
            boolean low = lab.value < lab.min;
            boolean high = lab.value > lab.max;

            if (low || high) {
                sb.append("• ").append(lab.name)
                        .append(" = ").append(lab.value)
                        .append(" (референтен интервал: ")
                        .append(lab.min).append(" - ").append(lab.max).append(")\n");
            }
        }

        sb.append("\nСимптоми:\n");
        for (UserSymptomWithDetails s : symptoms) {
            sb.append("• ").append(s.symptomName).append("\n");
        }

        sb.append("\nТова не е диагноза, а информационен анализ. Обсъдете резултатите с лекар.\n");

        return sb.toString();
    }
}
