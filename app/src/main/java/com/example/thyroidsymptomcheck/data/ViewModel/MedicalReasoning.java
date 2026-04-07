package com.example.thyroidsymptomcheck.data.ViewModel;

import com.example.thyroidsymptomcheck.data.dto.LabResultFullInfo;
import com.example.thyroidsymptomcheck.data.dto.UserSymptomWithDetails;
import com.example.thyroidsymptomcheck.data.entities.Symptom;
import com.example.thyroidsymptomcheck.data.entities.SymptomLabLink;
import com.example.thyroidsymptomcheck.data.model.ConditionScore;
import com.example.thyroidsymptomcheck.data.model.ConditionType;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class MedicalReasoning {

    public static List<ConditionScore> evaluate(List<UserSymptomWithDetails> symptoms, List<LabResultFullInfo> labs) {
        int hypo = 0, hyper = 0, vitD = 0, calcium = 0, magnesium = 0;

        for (UserSymptomWithDetails s : symptoms) {
            String name = s.symptomName.toLowerCase();
            if (name.contains("суха кожа")) hypo += 2;
            if (name.contains("запек")) hypo += 2;
            if (name.contains("умора")) { hypo += 1; vitD += 1; }
            if (name.contains("надебеляване")) hypo += 2;
            if (name.contains("студени крайници")) hypo += 1;
            if (name.contains("учестено сърцебиене")) hyper += 2;
            if (name.contains("тревожност")) hyper += 1;
            if (name.contains("отслабване")) hyper += 2;
            if (name.contains("крампи") || name.contains("спазми")) magnesium += 2;
        }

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
            if (param.equals("VITAMIN D") && low) vitD += 4;
            if (param.equals("CALCIUM") && low) calcium += 4;
            if (param.equals("MAGNESIUM") && low) magnesium += 4;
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

    public static String explain(ConditionScore top, List<UserSymptomWithDetails> symptoms, List<LabResultFullInfo> labs, List<SymptomLabLink> links, List<Symptom> allSymptoms) {
        if (top == null || top.score <= 2) return "Няма достатъчно изразени данни за конкретен анализ.";

        StringBuilder sb = new StringBuilder();
        sb.append("АНАЛИЗ: ").append(translateCondition(top.condition)).append("\n");
        sb.append("Вероятност: ").append(top.score > 10 ? "Висока" : "Средна").append("\n");
        sb.append("------------------------------------------\n\n");

        // 1. Директни доказателства за това състояние
        sb.append("ОСНОВНИ АРГУМЕНТИ:\n");
        boolean foundKeyLab = false;
        for (LabResultFullInfo lab : labs) {
            // Показваме само отклоненията, които са свързани с водещото състояние
            if (isLabRelatedToCondition(lab, top.condition)) {
                sb.append("• ").append(lab.name).append(" (").append(lab.value).append(")")
                  .append(lab.value > lab.max ? " е над нормата" : " е под нормата")
                  .append(", което е типичен маркер.\n");
                foundKeyLab = true;
            }
        }
        if (!foundKeyLab) sb.append("• Лабораторните резултати са в норма, състоянието се предполага само по симптоми.\n");

        // 2. Обяснение на твоите симптоми чрез резултатите
        sb.append("\nВРЪЗКА СЪС СИМПТОМИТЕ:\n");
        int count = 0;
        for (UserSymptomWithDetails s : symptoms) {
            List<SymptomLabLink> related = links.stream().filter(l -> l.symptomId == s.symptomId).collect(Collectors.toList());
            for (SymptomLabLink link : related) {
                for (LabResultFullInfo lab : labs) {
                    if (lab.parameterId == link.paramId && isAbnormalMatch(lab, link.relation)) {
                        sb.append("• ").append(s.symptomName).append(" вероятно се дължи на ").append(lab.name).append(".\n");
                        count++;
                    }
                }
            }
            if (count >= 3) break; // Показваме само топ 3 най-важни връзки, за да не се трупат
        }

        // 3. Други отклонения (ако има такива, които не са свързани с основното)
        StringBuilder otherLabs = new StringBuilder();
        for (LabResultFullInfo lab : labs) {
            if ((lab.value < lab.min || lab.value > lab.max) && !isLabRelatedToCondition(lab, top.condition)) {
                otherLabs.append(lab.name).append(", ");
            }
        }
        if (otherLabs.length() > 0) {
            sb.append("\nЗАБЕЛЕЖКА: Имате отклонения и при ").append(otherLabs.substring(0, otherLabs.length() - 2))
              .append(", които може да изискват отделно внимание.\n");
        }

        return sb.toString();
    }

    private static boolean isLabRelatedToCondition(LabResultFullInfo lab, ConditionType type) {
        String name = lab.name.toUpperCase();
        boolean abnormal = lab.value < lab.min || lab.value > lab.max;
        if (!abnormal) return false;

        switch (type) {
            case HYPOTHYROIDISM: return name.equals("TSH") || name.equals("FT4");
            case HYPERTHYROIDISM: return name.equals("TSH") || name.equals("FT4") || name.equals("FT3");
            case VITAMIN_D_DEFICIENCY: return name.contains("VITAMIN D");
            case CALCIUM_DEFICIENCY: return name.contains("CALCIUM");
            case MAGNESIUM_DEFICIENCY: return name.contains("MAGNESIUM");
            default: return false;
        }
    }

    private static boolean isAbnormalMatch(LabResultFullInfo lab, String relation) {
        if (relation.equalsIgnoreCase("high")) return lab.value > lab.max;
        if (relation.equalsIgnoreCase("low")) return lab.value < lab.min;
        return false;
    }

    private static String translateCondition(ConditionType type) {
        switch (type) {
            case HYPOTHYROIDISM: return "ХИПОТИРЕОИДИЗЪМ";
            case HYPERTHYROIDISM: return "ХИПЕРТИРЕОИДИЗЪМ";
            case VITAMIN_D_DEFICIENCY: return "ДЕФИЦИТ НА ВИТАМИН D";
            case CALCIUM_DEFICIENCY: return "ДЕФИЦИТ НА КАЛЦИЙ";
            case MAGNESIUM_DEFICIENCY: return "ДЕФИЦИТ НА МАГНЕЗИЙ";
            default: return type.name();
        }
    }
}
